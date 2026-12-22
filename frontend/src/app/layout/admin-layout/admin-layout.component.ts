import { Component, computed, inject, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';

import { PAPEL, PAPEL_LABEL } from '../../core/auth/models/papel';
import { AuthStateService } from '../../core/auth/services/auth-state.service';
import { API_URL } from '../../core/config/api.config';
import { ChangePasswordComponent } from '../change-password/change-password.component';
import { SidebarComponent } from '../sidebar/sidebar.component';

@Component({
  selector: 'app-admin-layout',
  standalone: true,
  imports: [RouterOutlet, SidebarComponent, ChangePasswordComponent],
  templateUrl: './admin-layout.component.html',
})
export class AdminLayoutComponent {
  private readonly authState = inject(AuthStateService);

  readonly isMenuOpen = signal(false);
  readonly isChangingPassword = signal(false);
  readonly currentUser = this.authState.currentUser;

  readonly userInitials = computed(() => {
    const name = this.currentUser()?.name?.trim();

    if (!name) {
      return 'U';
    }

    return name
      .split(/\s+/)
      .slice(0, 2)
      .map((part) => part.charAt(0).toUpperCase())
      .join('');
  });

  readonly photoUrl = computed(() => {
    const user = this.currentUser();

    return user?.hasPhoto ? `${API_URL}/entidades/${user.code}/foto` : null;
  });

  /** O papel de Administrador do Sistema prevalece; senão, os demais papéis, exceto Usuário. */
  readonly userRoleLabel = computed(() => {
    const roles = this.currentUser()?.roles ?? [];

    if (roles.includes(PAPEL.ADMINISTRADOR_SISTEMA)) {
      return PAPEL_LABEL[PAPEL.ADMINISTRADOR_SISTEMA];
    }

    const labels = roles
      .filter((role) => role !== PAPEL.USUARIO)
      .map((role) => PAPEL_LABEL[role] ?? `Papel ${role}`);

    return labels.length > 0 ? labels.join(', ') : PAPEL_LABEL[PAPEL.USUARIO];
  });

  toggleMenu(): void {
    this.isMenuOpen.update((open) => !open);
  }

  closeMenu(): void {
    this.isMenuOpen.set(false);
  }

  logout(): void {
    this.authState.logout();
  }
}
