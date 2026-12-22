import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';

import { API_URL } from '@/app/core/config/api.config';
import { AuthStateService } from '../services/auth-state.service';
import { AuthTokenService } from '../services/auth-token.service';

/** O login e a restauração da sessão tratam o próprio 401. */
const SESSION_URLS = new Set([`${API_URL}/auth/login`, `${API_URL}/auth/me`]);

/**
 * Envia o token nas chamadas à API. Um 401 fora do login indica sessão vencida ou acesso retirado:
 * o usuário volta para a tela de login.
 */
export const authInterceptor: HttpInterceptorFn = (request, next) => {
  if (!request.url.startsWith(API_URL)) {
    return next(request);
  }

  const token = inject(AuthTokenService).token();
  const authenticated = token
    ? request.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : request;
  const auth = inject(AuthStateService);

  return next(authenticated).pipe(
    catchError((error: unknown) => {
      if (
        error instanceof HttpErrorResponse &&
        error.status === 401 &&
        !SESSION_URLS.has(request.url)
      ) {
        auth.expire();
      }

      return throwError(() => error);
    }),
  );
};
