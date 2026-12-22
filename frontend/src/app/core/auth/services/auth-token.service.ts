import { Injectable, signal } from '@angular/core';

const STORAGE_KEY = 'startup-platform.token';

/** Guarda o token do login no `localStorage`, para a sessão sobreviver ao recarregar a página. */
@Injectable({ providedIn: 'root' })
export class AuthTokenService {
  private readonly tokenState = signal<string | null>(this.read());

  readonly token = this.tokenState.asReadonly();

  set(token: string): void {
    localStorage.setItem(STORAGE_KEY, token);
    this.tokenState.set(token);
  }

  clear(): void {
    localStorage.removeItem(STORAGE_KEY);
    this.tokenState.set(null);
  }

  private read(): string | null {
    try {
      return localStorage.getItem(STORAGE_KEY);
    } catch {
      return null;
    }
  }
}
