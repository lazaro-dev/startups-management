import { API_URL } from '@/app/core/config/api.config';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { FaseListComponent } from './fase-list.component';

const URL = `${API_URL}/fases`;
const IDEIA = { code: 1, description: 'Ideia', position: 1, criteria: null };

describe('cadastro de Fase', () => {
  let fixture: ComponentFixture<FaseListComponent>;
  let http: HttpTestingController;
  let element: HTMLElement;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    fixture = TestBed.createComponent(FaseListComponent);
    http = TestBed.inject(HttpTestingController);
    element = fixture.nativeElement;
    await fixture.whenStable();
    http
      .expectOne((request) => request.url === URL)
      .flush({ content: [IDEIA], page: 1, size: 10, totalItems: 1, totalPages: 1 });
    await fixture.whenStable();
  });

  async function click(text: string) {
    const buttons = [...element.querySelectorAll('button')];
    buttons.find((button) => button.textContent?.trim().endsWith(text))!.click();
    await fixture.whenStable();
  }

  async function type(key: string, value: string) {
    const field = element.querySelector<HTMLInputElement | HTMLTextAreaElement>(
      `#crud-form-${key}`,
    )!;
    field.value = value;
    field.dispatchEvent(new Event('input'));
    await fixture.whenStable();
    return field;
  }

  it('envia a ordem como número e os critérios com quebras de linha', async () => {
    await click('Nova Fase');
    await type('description', 'Tração');

    expect((await type('position', '0')).value).toBe('0');
    await click('Salvar');
    expect(element.textContent).toContain('Informe um número de 1 a 99.');

    expect((await type('position', '5a')).value).toBe('5');
    const criteria = await type('criteria', 'Linha 1\nLinha 2');
    expect(criteria.tagName).toBe('TEXTAREA');
    await click('Salvar');

    const { request } = http.expectOne({ method: 'POST', url: URL });
    expect(request.body).toEqual({
      description: 'Tração',
      position: 5,
      criteria: 'Linha 1\nLinha 2',
    });
  });

  it('edita usando o código na URL', async () => {
    await click('Editar');
    await type('position', '2');
    await click('Salvar');

    const { request } = http.expectOne({ method: 'PUT', url: `${URL}/1` });
    expect(request.body).toEqual({ description: 'Ideia', position: 2, criteria: '' });
  });
});
