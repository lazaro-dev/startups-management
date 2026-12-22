import { Component, inject } from '@angular/core';

import { estadoField } from '@/app/features/estados/fields/estado.field';
import { CrudPageComponent } from '@/app/shared/components/crud-page/crud-page.component';
import { CrudConfig } from '@/app/shared/crud/crud.model';
import { Cidade, CidadeRequest } from '../../models/cidade.model';
import { CidadeService } from '../../services/cidade.service';

@Component({
  selector: 'app-cidade-list',
  standalone: true,
  imports: [CrudPageComponent],
  template: `<ui-crud-page [config]="config" [service]="service" />`,
})
export class CidadeListComponent {
  readonly service = inject(CidadeService);

  readonly config: CrudConfig<Cidade, CidadeRequest> = {
    title: 'Cidades',
    description: 'Cidades de cada estado.',
    icon: '⌂',
    createLabel: 'Nova Cidade',
    editLabel: 'Editar Cidade',
    searchPlaceholder: 'Pesquisar por UF ou nome...',
    rowKey: 'id',
    getId: (cidade) => cidade.id,
    columns: [
      { title: 'UF', key: 'uf', styles: 'w-20' },
      { title: 'Código', key: 'code', styles: 'w-24' },
      { title: 'Descrição', key: 'description' },
      { title: 'Bairros', key: 'districtCount', styles: 'w-28' },
    ],
    fields: [
      // O estado faz parte do código da cidade, por isso não muda depois de criado.
      { ...estadoField(), readonlyOnEdit: true },
      {
        key: 'description',
        label: 'Descrição',
        errorMessage: 'Informe uma descrição com até 50 caracteres.',
        placeholder: 'Ex.: Petrolina',
        required: true,
        maxLength: 50,
      },
    ],
  };
}
