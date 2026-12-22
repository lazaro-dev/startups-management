import { HttpErrorResponse } from '@angular/common/http';

/** Formato do `ErrorResponse` do backend. */
interface ApiError {
  status: number;
  message: string;
  errors?: Record<string, string>;
}

/** Mensagem da API para erros do usuário (4xx); para os demais, a mensagem alternativa. */
export function getApiErrorMessage(error: unknown, fallback: string): string {
  if (!(error instanceof HttpErrorResponse) || error.status < 400 || error.status >= 500) {
    return fallback;
  }

  const body = error.error as Partial<ApiError> | null;
  const fieldErrors = Object.values(body?.errors ?? {});

  return fieldErrors.length > 0 ? fieldErrors.join(' ') : (body?.message ?? fallback);
}
