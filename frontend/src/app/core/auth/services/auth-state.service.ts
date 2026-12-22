import { HttpClient } from '@angular/common/http';
import { computed, inject, Injectable, signal } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, map, Observable, of, tap } from 'rxjs';

import { API_URL } from '@/app/core/config/api.config';
import { CurrentUser, LoginResponse } from '../models/current-user.model';
import { PAPEL } from '../models/papel';
import { AuthTokenService } from './auth-token.service';

/** Sessão do usuário: login, logout e permissões pelos papéis ativos. */
@Injectable({ providedIn: 'root' })
export class AuthStateService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly tokens = inject(AuthTokenService);
  private readonly url = `${API_URL}/auth`;

  private readonly userState = signal<CurrentUser | null>(null);

  readonly currentUser = this.userState.asReadonly();
  readonly isAuthenticated = computed(() => this.currentUser() !== null);
  readonly isAdmin = computed(
    () => this.currentUser()?.roles.includes(PAPEL.ADMINISTRADOR_SISTEMA) ?? false,
  );

  login(login: string, password: string): Observable<CurrentUser> {
    return this.http.post<LoginResponse>(`${this.url}/login`, { login, password }).pipe(
      tap(({ token }) => this.tokens.set(token)),
      map(({ user }) => user),
      tap((user) => this.userState.set(user)),
    );
  }

  /** Ao abrir a aplicação: recupera o usuário do token salvo. Um token vencido é descartado. */
  restore(): Observable<CurrentUser | null> {
    if (!this.tokens.token()) {
      return of(null);
    }

    return this.http.get<CurrentUser>(`${this.url}/me`).pipe(
      tap((user) => this.userState.set(user)),
      catchError(() => {
        this.clear();
        return of(null);
      }),
    );
  }

  changePassword(currentPassword: string, newPassword: string): Observable<void> {
    return this.http.put<void>(`${this.url}/senha`, { currentPassword, newPassword });
  }

  logout(): void {
    this.clear();
    this.router.navigate(['/login']);
  }

  /** A sessão expirou ou o acesso foi retirado: volta ao login e depois retorna à mesma tela. */
  expire(): void {
    if (!this.tokens.token() && !this.isAuthenticated()) {
      return;
    }

    this.clear();
    this.router.navigate(['/login'], {
      queryParams: { returnUrl: this.router.url, expired: true },
    });
  }

  /** O Administrador do Sistema tem acesso a tudo; os demais precisam de um dos papéis. */
  hasRole(roles: readonly number[]): boolean {
    const user = this.currentUser();

    return user !== null && (this.isAdmin() || roles.some((role) => user.roles.includes(role)));
  }

  private clear(): void {
    this.tokens.clear();
    this.userState.set(null);
  }
}
