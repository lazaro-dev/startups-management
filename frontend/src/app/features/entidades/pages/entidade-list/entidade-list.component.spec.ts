import { API_URL } from '@/app/core/config/api.config';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Entidade } from '../../models/entidade.model';
import { EntidadeListComponent } from './entidade-list.component';

const API = API_URL;
const ANA: Entidade = {
  code: 1,
  description: 'Ana',
  type: 'F',
  cpf: '52998224725',
  rg: null,
  cnpj: null,
  stateRegistration: null,
  corporateName: null,
  nickname: null,
  sex: 'F',
  birthDate: '1990-05-01',
  age: 36,
  createdAt: '2026-12-20T10:00:00',
  segmentCode: null,
  segmentDescription: null,
  hasPhoto: true,
  activeRoles: 'Usuário',
  login: null,
};

/** Exercita também campos condicionais, data, opções fixas e imagem do formulário genérico. */
describe('cadastro de Entidade', () => {
  let fixture: ComponentFixture<EntidadeListComponent>;
  let http: HttpTestingController;
  let element: HTMLElement;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    URL.createObjectURL = vi.fn(() => 'blob:foto');
    URL.revokeObjectURL = vi.fn();
    fixture = TestBed.createComponent(EntidadeListComponent);
    http = TestBed.inject(HttpTestingController);
    element = fixture.nativeElement;
    await fixture.whenStable();
    await respondList([ANA]);
  });

  afterEach(() => {
    http.verify();
    vi.restoreAllMocks();
  });

  async function respondList(content: Entidade[]) {
    http
      .expectOne((r) => r.method === 'GET' && r.url === `${API}/entidades`)
      .flush({ content, page: 1, size: 10, totalItems: content.length, totalPages: 1 });
    await fixture.whenStable();
  }

  async function click(text: string, root: ParentNode = element) {
    const buttons = [...root.querySelectorAll('button')];
    buttons.find((button) => button.textContent?.trim().endsWith(text))!.click();
    await fixture.whenStable();
  }

  function field(key: string) {
    return element.querySelector<HTMLInputElement>(`#crud-form-${key}`);
  }

  async function type(key: string, value: string) {
    field(key)!.value = value;
    field(key)!.dispatchEvent(new Event('input'));
    await fixture.whenStable();
  }

  async function choose(key: string, label: string) {
    field(key)!.click();
    await new Promise((resolve) => setTimeout(resolve, 10));
    await fixture.whenStable();
    [...element.querySelectorAll<HTMLElement>('[role=option]')]
      .find((option) => option.textContent?.trim() === label)!
      .click();
    await fixture.whenStable();
  }

  it('lista com foto, documento com máscara e papéis', () => {
    const photo = element.querySelector<HTMLImageElement>('tbody img')!;
    expect(photo.src).toMatch(/\/entidades\/1\/foto\?v=\d+$/);
    expect(element.textContent).toContain('529.982.247-25');
    expect(element.textContent).toContain('Usuário');
  });

  it('mostra os campos do tipo escolhido e envia os demais como nulos', async () => {
    await click('Nova Entidade');
    expect(field('cpf')).toBeNull();
    expect(field('cnpj')).toBeNull();

    await type('description', 'Pet Care');
    await choose('type', 'Pessoa física');
    expect(field('cpf')).not.toBeNull();
    await type('cpf', '529.982.247-25');
    await type('birthDate', '2000-01-31');

    await choose('type', 'Pessoa jurídica');
    expect(field('cpf')).toBeNull();
    await type('cnpj', '12abc34501de35');
    expect(field('cnpj')!.value).toBe('12.ABC.345/01DE-35');

    await click('Salvar');
    const { request } = http.expectOne({ method: 'POST', url: `${API}/entidades` });
    expect(request.body).toEqual({
      description: 'Pet Care',
      type: 'J',
      nickname: '',
      cpf: null,
      rg: null,
      sex: null,
      birthDate: null,
      cnpj: '12ABC34501DE35',
      corporateName: '',
      stateRegistration: '',
      segmentCode: null,
      login: '',
      password: null,
    });
  });

  it('envia a foto depois de salvar e mostra o erro dela sem desfazer o cadastro', async () => {
    await click('Editar');
    expect(field('cpf')!.value).toBe('529.982.247-25');
    expect(field('sex')!.value).toBe('Feminino');
    expect(field('birthDate')!.value).toBe('1990-05-01');

    const input = element.querySelector<HTMLInputElement>('#crud-form-image')!;
    const photo = new File(['x'], 'foto.png', { type: 'image/png' });
    Object.defineProperty(input, 'files', { value: [photo] });
    input.dispatchEvent(new Event('change'));
    await fixture.whenStable();
    expect(element.querySelector<HTMLImageElement>('[role=dialog] img')!.src).toBe('blob:foto');

    await click('Salvar');
    http.expectOne({ method: 'PUT', url: `${API}/entidades/1` }).flush(ANA);
    const upload = http.expectOne({ method: 'PUT', url: `${API}/entidades/1/foto` });
    expect((upload.request.body as FormData).get('file')).toBe(photo);
    upload.flush(
      { status: 400, message: 'A imagem deve ter no máximo 2 MB.' },
      { status: 400, statusText: 'Bad Request' },
    );
    await fixture.whenStable();
    await respondList([ANA]);

    expect(element.querySelector('[role=dialog]')).toBeNull();
    expect(element.textContent).toContain(
      'O registro foi salvo, mas a imagem não: A imagem deve ter',
    );
  });

  it('remove a foto', async () => {
    await click('Editar');
    await click('Remover');
    await click('Salvar');
    http.expectOne({ method: 'PUT', url: `${API}/entidades/1` }).flush(ANA);
    http.expectOne({ method: 'DELETE', url: `${API}/entidades/1/foto` }).flush(null);
    await fixture.whenStable();
    await respondList([ANA]);
    expect(element.textContent).toContain('Registro salvo com sucesso!');
  });

  it('lista, cancela e reativa papéis, e recarrega a listagem ao fechar', async () => {
    vi.spyOn(window, 'confirm').mockReturnValue(true);
    await click('Papéis');
    const roles = `${API}/entidades/1/relacoes`;
    const ativo = {
      relationCode: 1,
      relationDescription: 'Usuário',
      startDate: '2026-12-01T10:00:00',
      cancelDate: null,
      active: true,
      responsibleCode: null,
      responsibleName: null,
    };
    http.expectOne(roles).flush([ativo]);
    await fixture.whenStable();
    const dialog = element.querySelector('[role=dialog]')!;
    expect(dialog.textContent).toContain('01/12/2026');

    await click('Cancelar', dialog);
    http.expectOne({ method: 'DELETE', url: `${roles}/1` }).flush(null);
    await fixture.whenStable();
    http.expectOne(roles).flush([{ ...ativo, active: false, cancelDate: '2026-12-20T10:00:00' }]);
    await fixture.whenStable();
    expect(dialog.textContent).toContain('Cancelado em 20/12/2026');

    await click('Reativar', dialog);
    const reactivate = http.expectOne({ method: 'POST', url: roles });
    expect(reactivate.request.body).toEqual({ relationCode: 1, responsibleCode: null });
    reactivate.flush(ativo);
    await fixture.whenStable();
    http.expectOne(roles).flush([ativo]);
    await fixture.whenStable();

    await click('×', dialog);
    await respondList([ANA]);
    expect(element.querySelector('[role=dialog]')).toBeNull();
  });
});
