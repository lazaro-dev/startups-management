import { Component, inject } from '@angular/core';

import { Estado, EstadoRequest } from '@/app/features/estados/models/estado.model';
import { EstadoService } from '@/app/features/estados/services/estado.service';
import { CrudPageComponent } from '@/app/shared/components/crud-page/crud-page.component';
import { CrudConfig } from '@/app/shared/crud/crud.model';

@Component({
  selector: 'app-estado-list',
  standalone: true,
  imports: [CrudPageComponent],
  template: `<ui-crud-page [config]="config" [service]="service" />`,
})
export class EstadoListComponent {
  readonly service = inject(EstadoService);

  readonly config: CrudConfig<Estado, EstadoRequest> = {
    title: 'Estados',
    description: 'Gerencie os estados brasileiros cadastrados no sistema.',
    icon: '⌖',
    createLabel: 'Novo Estado',
    editLabel: 'Editar Estado',
    searchPlaceholder: 'Pesquisar por UF ou nome...',
    rowKey: 'uf',
    getId: (estado) => estado.uf,
    columns: [
      { title: 'UF', key: 'uf', styles: 'w-28' },
      { title: 'Descrição', key: 'description' },
    ],
    fields: [
      {
        key: 'uf',
        label: 'UF',
        errorMessage: 'Informe uma UF com exatamente duas letras.',
        placeholder: 'Ex.: BA',
        required: true,
        maxLength: 2,
        pattern: /^[A-Z]{2}$/,
        uppercase: true,
        lettersOnly: true,
        readonlyOnEdit: true,
      },
      {
        key: 'description',
        label: 'Descrição',
        errorMessage: 'Informe uma descrição com até 40 caracteres.',
        placeholder: 'Ex.: Bahia',
        required: true,
        maxLength: 40,
      },
    ],
  };
}
