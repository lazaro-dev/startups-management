import { API_URL } from '@/app/core/config/api.config';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { LogradouroListComponent } from './logradouro-list.component';

const API = API_URL;
const RUA = {
  cep: '56300000',
  typeCode: 1,
  typeDescription: 'Rua',
  description: 'Joaquim Nabuco',
  uf: 'PE',
  cityCode: 1,
  cityDescription: 'Petrolina',
  districtCode: 1,
  districtDescription: 'Centro',
};

/** Exercita também o `ui-select` e a dependência entre campos do formulário. */
describe('cadastro de Logradouro', () => {
  let fixture: ComponentFixture<LogradouroListComponent>;
  let http: HttpTestingController;
  let element: HTMLElement;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    fixture = TestBed.createComponent(LogradouroListComponent);
    http = TestBed.inject(HttpTestingController);
    element = fixture.nativeElement;
    await fixture.whenStable();
    await respond('logradouros', [RUA]);
  });

  afterEach(() => http.verify());

  async function respond(resource: string, content: object[]) {
    const call = http.expectOne((r) => r.method === 'GET' && r.url === `${API}/${resource}`);
    call.flush({ content, page: 1, size: 10, totalItems: content.length, totalPages: 1 });
    await fixture.whenStable();
    return call.request.params;
  }

  async function click(text: string) {
    const buttons = [...element.querySelectorAll('button')];
    buttons.find((button) => button.textContent?.trim().endsWith(text))!.click();
    await fixture.whenStable();
  }

  function field(key: string) {
    return element.querySelector<HTMLInputElement>(`#crud-form-${key}`)!;
  }

  async function type(key: string, value: string) {
    field(key).value = value;
    field(key).dispatchEvent(new Event('input'));
    await fixture.whenStable();
  }

  /** O intervalo deixa passar o timer que antecede a consulta, mesmo quando ele é de 0 ms. */
  async function wait(ms = 10) {
    await new Promise((resolve) => setTimeout(resolve, ms));
    await fixture.whenStable();
  }

  async function open(key: string) {
    field(key).click();
    await wait();
  }

  async function press(key: string, name: string) {
    field(key).dispatchEvent(new KeyboardEvent('keydown', { key: name, bubbles: true }));
    await fixture.whenStable();
  }

  async function choose(label: string) {
    const options = [...element.querySelectorAll<HTMLElement>('[role=option]')];
    options.find((option) => option.textContent?.trim() === label)!.click();
    await fixture.whenStable();
  }

  it('mostra o CEP com máscara e o endereço por extenso', () => {
    expect(element.textContent).toContain('56300-000');
    expect(element.textContent).toContain('Rua Joaquim Nabuco');
    expect(element.textContent).toContain('Petrolina/PE');
  });

  it('libera estado, cidade e bairro em cadeia e envia os códigos', async () => {
    await click('Novo Logradouro');
    expect(field('cityCode').disabled).toBe(true);
    expect(field('districtCode').disabled).toBe(true);

    await type('cep', '56300-001x');
    expect(field('cep').value).toBe('56300-001');
    await type('description', 'Nova');

    await open('typeCode');
    await respond('tipos-logradouro', [{ code: 1, description: 'Rua' }]);
    await choose('Rua');

    await open('uf');
    await respond('estados', [{ uf: 'PE', description: 'Pernambuco' }]);
    await choose('PE - Pernambuco');
    expect(field('uf').value).toBe('PE - Pernambuco');
    expect(field('districtCode').disabled).toBe(true);

    await open('cityCode');
    const cityParams = await respond('cidades', [
      { id: 'PE-1', code: 1, description: 'Petrolina' },
    ]);
    expect(cityParams.get('uf')).toBe('PE');
    await choose('Petrolina');

    await open('districtCode');
    const params = await respond('bairros', [
      { id: 'PE-1-3', code: 3, description: 'Vila Eduardo' },
    ]);
    expect([params.get('uf'), params.get('cityCode')]).toEqual(['PE', '1']);
    await press('districtCode', 'Enter');
    expect(field('districtCode').value).toBe('Vila Eduardo');

    await click('Salvar');
    const { request } = http.expectOne({ method: 'POST', url: `${API}/logradouros` });
    expect(request.body).toEqual({
      cep: '56300001',
      typeCode: 1,
      description: 'Nova',
      uf: 'PE',
      cityCode: 1,
      districtCode: 3,
    });
  });

  it('na edição mostra as descrições e limpa cidade e bairro ao trocar o estado', async () => {
    await click('Editar');
    expect(field('cep').disabled).toBe(true);
    expect(field('cityCode').value).toBe('Petrolina');
    expect(field('districtCode').value).toBe('Centro');

    await open('uf');
    await respond('estados', [{ uf: 'BA', description: 'Bahia' }]);
    await choose('BA - Bahia');
    expect(field('cityCode').value).toBe('');
    expect(field('cityCode').disabled).toBe(false);
    expect(field('districtCode').value).toBe('');
    expect(field('districtCode').disabled).toBe(true);

    await click('Salvar');
    expect(element.textContent).toContain('Selecione a cidade.');
  });

  it('pesquisa as opções ao digitar e volta à opção anterior se nada for escolhido', async () => {
    await click('Editar');
    await type('cityCode', 'rec');
    await wait(350);
    const params = await respond('cidades', [{ id: 'PE-2', code: 2, description: 'Recife' }]);
    expect(params.get('search')).toBe('rec');

    await press('cityCode', 'Escape');
    expect(element.querySelector('[role=dialog]')).not.toBeNull();
    expect(field('cityCode').value).toBe('Petrolina');

    await type('cityCode', '');
    field('cityCode').dispatchEvent(new Event('blur'));
    await wait(350);
    expect(field('cityCode').value).toBe('');
    expect(field('districtCode').disabled).toBe(true);
    await respond('cidades', []);
  });
});
