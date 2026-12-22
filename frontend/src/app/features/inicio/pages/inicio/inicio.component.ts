import { Component, computed, inject } from '@angular/core';
import { RouterLink } from '@angular/router';

import { PAPEL_LABEL } from '@/app/core/auth/models/papel';
import { AuthStateService } from '@/app/core/auth/services/auth-state.service';
import { NAVIGATION_ITEMS } from '@/app/layout/navigation';

/** Página inicial: boas-vindas, papéis do usuário e atalhos para as telas que ele pode abrir. */
@Component({
  selector: 'app-inicio',
  standalone: true,
  imports: [RouterLink],
  template: `
    <section class="space-y-6">
      <div>
        <h1 class="text-2xl font-bold text-slate-900">Olá, {{ user()?.name }}</h1>
        <p class="mt-1 text-sm text-slate-500">Seus papéis: {{ roleLabels() || 'nenhum' }}.</p>
      </div>

      @if (shortcuts().length > 0) {
        <div class="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
          @for (item of shortcuts(); track item.route) {
            <a
              [routerLink]="item.route"
              class="flex items-center gap-3 rounded-xl border border-slate-200 bg-white p-4 text-sm font-medium text-slate-700 shadow-sm transition hover:border-blue-300 hover:text-blue-700"
            >
              <span aria-hidden="true" class="text-xl">{{ item.icon }}</span>
              {{ item.label }}
            </a>
          }
        </div>
      } @else {
        <p class="rounded-xl border border-slate-200 bg-white p-6 text-sm text-slate-600">
          O seu perfil ainda não tem telas disponíveis. As telas de startups e projetos serão
          liberadas conforme os papéis.
        </p>
      }
    </section>
  `,
})
export class InicioComponent {
  private readonly auth = inject(AuthStateService);

  readonly user = this.auth.currentUser;
  readonly roleLabels = computed(() =>
    (this.user()?.roles ?? []).map((role) => PAPEL_LABEL[role] ?? `Papel ${role}`).join(', '),
  );
  readonly shortcuts = computed(() =>
    NAVIGATION_ITEMS.filter((item) => this.auth.hasRole(item.roles)),
  );
}
