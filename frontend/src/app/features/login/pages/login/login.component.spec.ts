import { API_URL } from '@/app/core/config/api.config';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter, Router } from '@angular/router';

import { LoginComponent } from './login.component';

const API = API_URL;

describe('tela de login', () => {
  let fixture: ComponentFixture<LoginComponent>;
  let http: HttpTestingController;
  let element: HTMLElement;
  let router: Router;

  function create(queryParams: Record<string, string> = {}): void {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(),
        provideHttpClientTesting(),
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { queryParamMap: convertToParamMap(queryParams) } },
        },
      ],
    });
    localStorage.clear();
    http = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
    vi.spyOn(router, 'navigateByUrl').mockResolvedValue(true);
    fixture = TestBed.createComponent(LoginComponent);
    element = fixture.nativeElement;
    fixture.detectChanges();
  }

  function type(id: string, value: string): void {
    const input = element.querySelector<HTMLInputElement>(`#${id}`)!;
    input.value = value;
    input.dispatchEvent(new Event('input'));
  }

  function submit(): void {
    element.querySelector('form')!.dispatchEvent(new Event('submit'));
    fixture.detectChanges();
  }

  afterEach(() => http.verify());

  it('entra e volta para a tela pedida', () => {
    create({ returnUrl: '/entidades' });
    type('login-login', 'admin');
    type('login-password', 'admin123');
    submit();

    const request = http.expectOne(`${API}/auth/login`);
    expect(request.request.body).toEqual({ login: 'admin', password: 'admin123' });
    request.flush({
      token: 't',
      expiresAt: '2026-12-22T00:00:00Z',
      user: { code: 1, name: 'Admin', login: 'admin', roles: [99], hasPhoto: false },
    });

    expect(router.navigateByUrl).toHaveBeenCalledWith('/entidades');
  });

  it('mostra a mensagem da API quando o login falha', () => {
    create();
    type('login-login', 'admin');
    type('login-password', 'errada');
    submit();

    http
      .expectOne(`${API}/auth/login`)
      .flush(
        { status: 401, message: 'Login ou senha inválidos.' },
        { status: 401, statusText: 'Unauthorized' },
      );
    fixture.detectChanges();

    expect(element.textContent).toContain('Login ou senha inválidos.');
    expect(router.navigateByUrl).not.toHaveBeenCalled();
  });

  it('não envia sem login e senha, e ignora returnUrl externo', () => {
    create({ returnUrl: '//site-malicioso.com', expired: 'true' });
    expect(element.textContent).toContain('Sua sessão expirou');

    submit();
    http.expectNone(`${API}/auth/login`);
    expect(element.textContent).toContain('Informe o login e a senha.');

    type('login-login', 'admin');
    type('login-password', 'admin123');
    submit();
    http.expectOne(`${API}/auth/login`).flush({
      token: 't',
      expiresAt: '2026-12-22T00:00:00Z',
      user: { code: 1, name: 'Admin', login: 'admin', roles: [99], hasPhoto: false },
    });
    expect(router.navigateByUrl).toHaveBeenCalledWith('/');
  });
});
