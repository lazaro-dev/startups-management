import { Component, inject } from '@angular/core';

import { GESTAO } from '@/app/core/auth/models/papel';
import { AuthStateService } from '@/app/core/auth/services/auth-state.service';
import { solucaoField } from '@/app/features/solucoes/fields/solucao.field';
import { CrudPageComponent } from '@/app/shared/components/crud-page/crud-page.component';
import { CrudConfig } from '@/app/shared/crud/crud.model';
import { formatDate } from '@/app/shared/format/date';
import { createLookupConfig } from '@/app/shared/crud/lookup.model';
import { Agenda, AgendaRequest } from '../../models/agenda.model';
import { AgendaService } from '../../services/agenda.service';

@Component({
  selector: 'app-agenda-list',
  standalone: true,
  imports: [CrudPageComponent],
  template: `<ui-crud-page [config]="config" [service]="service" [readOnly]="readOnly" />`,
})
export class AgendaListComponent {
  readonly service = inject(AgendaService);
  readonly readOnly = !inject(AuthStateService).hasRole(GESTAO);

  readonly config: CrudConfig<Agenda, AgendaRequest> = createLookupConfig<Agenda, AgendaRequest>(
    {
      title: 'Agendas',
      description: 'Ofertas de soluções (cursos, mentorias...) em um período.',
      icon: '▦',
      createLabel: 'Nova Agenda',
      editLabel: 'Editar Agenda',
    },
    {
      descriptionMaxLength: 50,
      columns: [
        { title: 'Solução', key: 'solutionDescription' },
        {
          title: 'Início',
          key: 'startDate',
          styles: 'w-28',
          value: (a) => formatDate(a.startDate),
        },
        { title: 'Fim', key: 'endDate', styles: 'w-28', value: (a) => formatDate(a.endDate) },
        { title: 'Situação', key: 'status', styles: 'w-32' },
        { title: 'Atendimentos', key: 'attendanceCount', styles: 'w-28' },
      ],
      fields: [
        solucaoField(),
        {
          key: 'startDate',
          label: 'Início',
          type: 'date',
          errorMessage: 'Informe uma data válida.',
        },
        {
          key: 'endDate',
          label: 'Fim',
          type: 'date',
          errorMessage: 'Informe uma data válida.',
          hint: 'Não pode ser anterior ao início.',
        },
        { key: 'notes', label: 'Observações', type: 'memo', errorMessage: '' },
      ],
    },
  );
}
