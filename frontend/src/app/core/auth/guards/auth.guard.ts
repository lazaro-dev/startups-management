import { inject } from '@angular/core';
import { CanActivateChildFn, CanActivateFn, Router } from '@angular/router';

import { AuthStateService } from '../services/auth-state.service';

/** Exige login; sem ele, vai para o login e depois volta à tela pedida. */
export const authGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthStateService);

  return (
    auth.isAuthenticated() ||
    inject(Router).createUrlTree(['/login'], { queryParams: { returnUrl: state.url } })
  );
};

/** A tela de login só aparece para quem ainda não entrou. */
export const guestGuard: CanActivateFn = () =>
  !inject(AuthStateService).isAuthenticated() || inject(Router).createUrlTree(['/']);

/**
 * Confere `data.roles` (papéis que podem abrir a rota). Rotas sem `roles` ficam abertas a qualquer
 * usuário logado. Sem permissão, volta para o início.
 */
export const roleGuard: CanActivateChildFn = (route) => {
  const roles = route.data['roles'] as number[] | undefined;

  return (
    !roles || inject(AuthStateService).hasRole(roles) || inject(Router).createUrlTree(['/inicio'])
  );
};
