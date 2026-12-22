import { Component, inject } from '@angular/core';

import { cidadeField } from '@/app/features/cidades/fields/cidade.field';
import { estadoField } from '@/app/features/estados/fields/estado.field';
import { CrudPageComponent } from '@/app/shared/components/crud-page/crud-page.component';
import { CrudConfig } from '@/app/shared/crud/crud.model';
import { Bairro, BairroRequest } from '../../models/bairro.model';
import { BairroService } from '../../services/bairro.service';

@Component({
  selector: 'app-bairro-list',
  standalone: true,
  imports: [CrudPageComponent],
  template: `<ui-crud-page [config]="config" [service]="service" />`,
})
export class BairroListComponent {
  readonly service = inject(BairroService);

  readonly config: CrudConfig<Bairro, BairroRequest> = {
    title: 'Bairros',
    description: 'Bairros de cada cidade.',
    icon: '▦',
    createLabel: 'Novo Bairro',
    editLabel: 'Editar Bairro',
    searchPlaceholder: 'Pesquisar por UF, cidade ou nome...',
    rowKey: 'id',
    getId: (bairro) => bairro.id,
    columns: [
      { title: 'UF', key: 'uf', styles: 'w-20' },
      { title: 'Cidade', key: 'cityDescription' },
      { title: 'Código', key: 'code', styles: 'w-24' },
      { title: 'Descrição', key: 'description' },
    ],
    fields: [
      // Estado e cidade fazem parte do código do bairro, por isso não mudam depois de criado.
      { ...estadoField(), readonlyOnEdit: true },
      { ...cidadeField(), readonlyOnEdit: true },
      {
        key: 'description',
        label: 'Descrição',
        errorMessage: 'Informe uma descrição com até 50 caracteres.',
        placeholder: 'Ex.: Areia Branca',
        required: true,
        maxLength: 50,
      },
    ],
  };
}
