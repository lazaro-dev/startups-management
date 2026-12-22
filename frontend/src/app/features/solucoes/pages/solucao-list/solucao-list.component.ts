import { Component, inject } from '@angular/core';

import { SolucaoService } from '@/app/features/solucoes/services/solucao.service';
import { CrudPageComponent } from '@/app/shared/components/crud-page/crud-page.component';
import { Lookup, LookupRequest, createLookupConfig } from '@/app/shared/crud/lookup.model';

@Component({
  selector: 'app-solucao-list',
  standalone: true,
  imports: [CrudPageComponent],
  template: `<ui-crud-page [config]="config" [service]="service" />`,
})
export class SolucaoListComponent {
  readonly service = inject(SolucaoService);

  readonly config = createLookupConfig<Lookup, LookupRequest>(
    {
      title: 'Soluções',
      description: 'Tipos de apoio oferecidos às startups.',
      icon: '✦',
      createLabel: 'Nova Solução',
      editLabel: 'Editar Solução',
    },
    {
      descriptionMaxLength: 30,
    },
  );
}
