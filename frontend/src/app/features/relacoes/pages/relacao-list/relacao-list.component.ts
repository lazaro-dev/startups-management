import { Component, inject } from '@angular/core';

import { RelacaoRequest } from '@/app/features/relacoes/models/relacao.model';
import { RelacaoService } from '@/app/features/relacoes/services/relacao.service';
import { CrudPageComponent } from '@/app/shared/components/crud-page/crud-page.component';
import { Lookup, createLookupConfig } from '@/app/shared/crud/lookup.model';

@Component({
  selector: 'app-relacao-list',
  standalone: true,
  imports: [CrudPageComponent],
  template: `<ui-crud-page [config]="config" [service]="service" />`,
})
export class RelacaoListComponent {
  readonly service = inject(RelacaoService);

  readonly config = createLookupConfig<Lookup, RelacaoRequest>(
    {
      title: 'Relações',
      description: 'Papéis que uma entidade pode ter no sistema.',
      icon: '⚭',
      createLabel: 'Nova Relação',
      editLabel: 'Editar Relação',
    },
    {
      descriptionMaxLength: 20,
      fields: [
        {
          key: 'code',
          label: 'Código',
          type: 'number',
          errorMessage: 'Informe um número de 1 a 99.',
          hint: 'Identifica o papel nas permissões do sistema.',
          required: true,
          maxLength: 2,
          pattern: /^0?[1-9]$|^[1-9][0-9]$/,
          readonlyOnEdit: true,
        },
      ],
    },
  );
}
