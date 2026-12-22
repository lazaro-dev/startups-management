import { API_URL } from '@/app/core/config/api.config';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EstadoListComponent } from '@/app/features/estados/pages/estado-list/estado-list.component';

const URL = `${API_URL}/estados`;
const BAHIA = { uf: 'BA', description: 'Bahia' };

/** Exercita a tela genérica por meio do cadastro de Estado. */
describe('ui-crud-page', () => {
  let fixture: ComponentFixture<EstadoListComponent>;
  let http: HttpTestingController;
  let element: HTMLElement;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    fixture = TestBed.createComponent(EstadoListComponent);
    http = TestBed.inject(HttpTestingController);
    element = fixture.nativeElement;
    await fixture.whenStable();
  });

  afterEach(() => {
    http.verify();
    vi.restoreAllMocks();
  });

  async function respondPage(page = 1, content = [BAHIA], totalPages = 2) {
    const { request, flush } = expectSearch();
    expect(request.params.get('page')).toBe(String(page));
    flush({ content, page, size: 10, totalItems: 11, totalPages });
    await fixture.whenStable();
    return request;
  }

  function expectSearch() {
    const call = http.expectOne((r) => r.method === 'GET' && r.url === URL);
    return { request: call.request, flush: (body: object) => call.flush(body) };
  }

  async function click(text: string) {
    const buttons = [...element.querySelectorAll('button')];
    buttons.find((button) => button.textContent?.trim().endsWith(text))!.click();
    await fixture.whenStable();
  }

  async function type(selector: string, value: string) {
    const input = element.querySelector<HTMLInputElement>(selector)!;
    input.value = value;
    input.dispatchEvent(new Event('input'));
    await fixture.whenStable();
    return input;
  }

  it('lista e troca de página', async () => {
    await respondPage();
    expect(element.textContent).toContain('Bahia');

    await click('Próxima');
    await respondPage(2, [{ uf: 'PE', description: 'Pernambuco' }]);
    expect(element.textContent).toContain('Pernambuco');
  });

  it('pesquisa no backend a partir da primeira página', async () => {
    await respondPage();
    await click('Próxima');
    await respondPage(2);

    await type('#crud-search', ' per ');
    await new Promise((resolve) => setTimeout(resolve, 350));
    const request = await respondPage(1);
    expect(request.params.get('search')).toBe('per');
  });

  it('valida, cria e mostra no formulário o erro da API', async () => {
    await respondPage();
    await click('Novo Estado');

    await click('Salvar');
    expect(element.textContent).toContain('Informe uma UF com exatamente duas letras.');

    const uf = await type('#crud-form-uf', 'p1e');
    expect(uf.value).toBe('PE');
    await type('#crud-form-description', ' Pernambuco ');
    await click('Salvar');

    const first = http.expectOne({ method: 'POST', url: URL });
    expect(first.request.body).toEqual({ uf: 'PE', description: 'Pernambuco' });
    first.flush({ status: 409, message: 'Já existe.' }, { status: 409, statusText: 'Conflict' });
    await fixture.whenStable();
    expect(element.querySelector('[role=dialog]')!.textContent).toContain('Já existe.');

    await click('Salvar');
    http.expectOne({ method: 'POST', url: URL }).flush({});
    await fixture.whenStable();
    await respondPage();
    expect(element.querySelector('[role=dialog]')).toBeNull();
    expect(element.textContent).toContain('Registro salvo com sucesso!');
  });

  it('edita enviando a chave, que fica bloqueada', async () => {
    await respondPage();
    await click('Editar');
    expect(element.querySelector<HTMLInputElement>('#crud-form-uf')!.disabled).toBe(true);

    await type('#crud-form-description', 'Bahia 2');
    await click('Salvar');
    const call = http.expectOne({ method: 'PUT', url: `${URL}/BA` });
    expect(call.request.body).toEqual({ uf: 'BA', description: 'Bahia 2' });
    call.flush({});
    await fixture.whenStable();
    await respondPage();
  });

  it('volta para a última página válida ao excluir o último item', async () => {
    vi.spyOn(window, 'confirm').mockReturnValue(true);
    await respondPage();
    await click('Próxima');
    await respondPage(2);

    await click('Excluir');
    http.expectOne({ method: 'DELETE', url: `${URL}/BA` }).flush(null);
    await fixture.whenStable();
    await respondPage(2, [], 1);
    await respondPage(1);
    expect(element.textContent).toContain('Registro excluído com sucesso!');
  });

  it('avisa quando a API está fora do ar', async () => {
    http.expectOne((r) => r.url === URL).error(new ProgressEvent('error'));
    await fixture.whenStable();
    expect(element.textContent).toContain('Verifique a conexão com a API.');
  });
});
