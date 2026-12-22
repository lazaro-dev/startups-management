import { API_URL } from '@/app/core/config/api.config';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import {
  ActivatedRouteSnapshot,
  provideRouter,
  Router,
  RouterStateSnapshot,
  UrlTree,
} from '@angular/router';

import { authGuard, roleGuard } from './guards/auth.guard';
import { authInterceptor } from './interceptors/auth.interceptor';
import { CurrentUser } from './models/current-user.model';
import { PAPEL } from './models/papel';
import { AuthStateService } from './services/auth-state.service';
import { AuthTokenService } from './services/auth-token.service';

const API = API_URL;
const KATIA: CurrentUser = {
  code: 13,
  name: 'Katia',
  login: 'katia',
  roles: [1, 5],
  hasPhoto: false,
};
const ADMIN: CurrentUser = {
  code: 1,
  name: 'Admin',
  login: 'admin',
  roles: [1, 99],
  hasPhoto: false,
};

describe('autenticação', () => {
  let http: HttpTestingController;
  let auth: AuthStateService;
  let tokens: AuthTokenService;
  let router: Router;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    http = TestBed.inject(HttpTestingController);
    auth = TestBed.inject(AuthStateService);
    tokens = TestBed.inject(AuthTokenService);
    router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
  });

  afterEach(() => http.verify());

  function login(user: CurrentUser): void {
    auth.login(user.login, 'senha123').subscribe();
    http
      .expectOne(`${API}/auth/login`)
      .flush({ token: `token-${user.login}`, expiresAt: '2026-12-22T00:00:00Z', user });
  }

  it('guarda o token do login e o envia nas chamadas à API', () => {
    login(KATIA);

    expect(auth.currentUser()).toEqual(KATIA);
    expect(localStorage.getItem('startup-platform.token')).toBe('token-katia');

    TestBed.inject(HttpClient).get(`${API}/estados`).subscribe();
    expect(http.expectOne(`${API}/estados`).request.headers.get('Authorization')).toBe(
      'Bearer token-katia',
    );
  });

  it('não envia o token para outros endereços', () => {
    login(KATIA);

    TestBed.inject(HttpClient).get('https://exemplo.com/x').subscribe();
    expect(http.expectOne('https://exemplo.com/x').request.headers.has('Authorization')).toBe(
      false,
    );
  });

  it('volta ao login quando a API responde 401 (sessão vencida)', () => {
    login(KATIA);

    TestBed.inject(HttpClient)
      .get(`${API}/estados`)
      .subscribe({ error: () => undefined });
    http.expectOne(`${API}/estados`).flush({}, { status: 401, statusText: 'Unauthorized' });

    expect(auth.isAuthenticated()).toBe(false);
    expect(tokens.token()).toBeNull();
    expect(router.navigate).toHaveBeenCalledWith(['/login'], expect.anything());
  });

  it('restaura a sessão do token salvo e descarta um token inválido', () => {
    tokens.set('salvo');
    auth.restore().subscribe();
    http.expectOne(`${API}/auth/me`).flush(KATIA);
    expect(auth.currentUser()).toEqual(KATIA);

    auth.restore().subscribe();
    http.expectOne(`${API}/auth/me`).flush({}, { status: 401, statusText: 'Unauthorized' });
    expect(auth.currentUser()).toBeNull();
    expect(tokens.token()).toBeNull();
    expect(router.navigate).not.toHaveBeenCalled();
  });

  it('logout limpa a sessão e vai para o login', () => {
    login(KATIA);
    auth.logout();

    expect(auth.isAuthenticated()).toBe(false);
    expect(localStorage.getItem('startup-platform.token')).toBeNull();
    expect(router.navigate).toHaveBeenCalledWith(['/login']);
  });

  it('permissões: o administrador do sistema acessa tudo; os demais, pelos papéis', () => {
    login(KATIA);
    expect(auth.hasRole([PAPEL.GERENTE])).toBe(true);
    expect(auth.hasRole([PAPEL.ADMINISTRADOR_SISTEMA])).toBe(false);

    login(ADMIN);
    expect(auth.hasRole([PAPEL.ANALISTA])).toBe(true);
  });

  it('guards: sem login vai para o login; sem papel volta ao início', () => {
    const state = { url: '/estados' } as RouterStateSnapshot;
    const route = (roles?: number[]) =>
      ({ data: roles ? { roles } : {} }) as ActivatedRouteSnapshot;
    const run = <T>(guard: () => T) => TestBed.runInInjectionContext(guard);

    const toLogin = run(() => authGuard(route(), state)) as UrlTree;
    expect(router.serializeUrl(toLogin)).toBe('/login?returnUrl=%2Festados');

    login(KATIA);
    expect(run(() => authGuard(route(), state))).toBe(true);
    expect(run(() => roleGuard(route(), state))).toBe(true);
    expect(run(() => roleGuard(route([PAPEL.GERENTE]), state))).toBe(true);

    const toHome = run(() => roleGuard(route([PAPEL.ADMINISTRADOR_SISTEMA]), state)) as UrlTree;
    expect(router.serializeUrl(toHome)).toBe('/inicio');
  });
});
