import { Component, inject } from '@angular/core';

import { Fase, FaseRequest } from '@/app/features/fases/models/fase.model';
import { FaseService } from '@/app/features/fases/services/fase.service';
import { CrudPageComponent } from '@/app/shared/components/crud-page/crud-page.component';
import { createLookupConfig } from '@/app/shared/crud/lookup.model';

@Component({
  selector: 'app-fase-list',
  standalone: true,
  imports: [CrudPageComponent],
  template: `<ui-crud-page [config]="config" [service]="service" />`,
})
export class FaseListComponent {
  readonly service = inject(FaseService);

  readonly config = createLookupConfig<Fase, FaseRequest>(
    {
      title: 'Fases',
      description: 'Etapas de evolução dos projetos, listadas pela ordem.',
      icon: '➤',
      createLabel: 'Nova Fase',
      editLabel: 'Editar Fase',
    },
    {
      descriptionMaxLength: 30,
      columns: [{ title: 'Ordem', key: 'position', styles: 'w-28' }],
      fields: [
        {
          key: 'position',
          label: 'Ordem',
          type: 'number',
          errorMessage: 'Informe um número de 1 a 99.',
          hint: 'Posição da fase na evolução do projeto.',
          required: true,
          maxLength: 2,
          pattern: /^0?[1-9]$|^[1-9][0-9]$/,
        },
        {
          key: 'criteria',
          label: 'Critérios',
          type: 'memo',
          errorMessage: '',
          placeholder: 'O que o projeto precisa atender nesta fase',
        },
      ],
    },
  );
}
