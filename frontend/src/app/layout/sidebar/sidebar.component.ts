import { Component, computed, inject, input, output } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';

import { AuthStateService } from '../../core/auth/services/auth-state.service';
import { NAVIGATION_ITEMS } from '../navigation';

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './sidebar.component.html',
})
export class SidebarComponent {
  private readonly authState = inject(AuthStateService);

  readonly isOpen = input(false);
  readonly close = output<void>();

  /** Só os itens que os papéis do usuário logado permitem abrir. */
  readonly visibleItems = computed(() =>
    NAVIGATION_ITEMS.filter((item) => this.authState.hasRole(item.roles)),
  );

  closeMenu(): void {
    this.close.emit();
  }
}
