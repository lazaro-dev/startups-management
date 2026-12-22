import { Component, inject } from '@angular/core';

import { TipoLogradouroService } from '@/app/features/tipos-logradouro/services/tipo-logradouro.service';
import { CrudPageComponent } from '@/app/shared/components/crud-page/crud-page.component';
import { Lookup, LookupRequest, createLookupConfig } from '@/app/shared/crud/lookup.model';

@Component({
  selector: 'app-tipo-logradouro-list',
  standalone: true,
  imports: [CrudPageComponent],
  template: `<ui-crud-page [config]="config" [service]="service" />`,
})
export class TipoLogradouroListComponent {
  readonly service = inject(TipoLogradouroService);

  readonly config = createLookupConfig<Lookup, LookupRequest>(
    {
      title: 'Tipos de Logradouro',
      description: 'Rua, avenida, travessa e outros tipos usados nos endereços.',
      icon: '⇄',
      createLabel: 'Novo Tipo de Logradouro',
      editLabel: 'Editar Tipo de Logradouro',
    },
    {
      descriptionMaxLength: 40,
    },
  );
}
