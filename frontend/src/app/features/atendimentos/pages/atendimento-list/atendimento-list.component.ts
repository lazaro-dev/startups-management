import { Component, inject } from '@angular/core';

import { PAPEL } from '@/app/core/auth/models/papel';
import { agendaField } from '@/app/features/agendas/fields/agenda.field';
import { entidadeField } from '@/app/features/entidades/fields/entidade.field';
import { solicitacaoField } from '@/app/features/solicitacoes/fields/solicitacao.field';
import { CrudPageComponent } from '@/app/shared/components/crud-page/crud-page.component';
import { CrudConfig } from '@/app/shared/crud/crud.model';
import { formatDate } from '@/app/shared/format/date';
import { Atendimento, AtendimentoRequest } from '../../models/atendimento.model';
import { AtendimentoService } from '../../services/atendimento.service';

@Component({
  selector: 'app-atendimento-list',
  standalone: true,
  imports: [CrudPageComponent],
  template: `<ui-crud-page [config]="config" [service]="service" />`,
})
export class AtendimentoListComponent {
  readonly service = inject(AtendimentoService);

  readonly config: CrudConfig<Atendimento, AtendimentoRequest> = {
    title: 'Atendimentos',
    description: 'Solicitações atendidas por meio de uma agenda, registradas pelo analista.',
    icon: '✓',
    createLabel: 'Novo Atendimento',
    editLabel: 'Editar Atendimento',
    searchPlaceholder: 'Pesquisar por solicitação, agenda, analista ou resultado...',
    rowKey: 'id',
    getId: (atendimento) => atendimento.id,
    columns: [
      { title: 'Data', key: 'date', styles: 'w-40', value: ({ date }) => formatDate(date, true) },
      {
        title: 'Solicitação',
        key: 'requestDescription',
        value: (a) => `${a.requestCode} - ${a.requestDescription}`,
      },
      { title: 'Startup', key: 'startupName' },
      { title: 'Agenda', key: 'agendaDescription' },
      { title: 'Solução', key: 'solutionDescription' },
      { title: 'Analista', key: 'analystName' },
      { title: 'Resultado', key: 'result', value: (a) => a.result ?? '' },
    ],
    fields: [
      // A solicitação faz parte do código do atendimento.
      { ...solicitacaoField(), readonlyOnEdit: true },
      agendaField(),
      entidadeField('analystCode', {
        label: 'Analista',
        labelKey: 'analystName',
        relation: PAPEL.ANALISTA,
      }),
      {
        key: 'date',
        label: 'Data e hora',
        type: 'datetime',
        errorMessage: 'Informe uma data válida.',
        hint: 'Vazio usa o momento atual.',
      },
      { key: 'result', label: 'Resultado obtido', type: 'memo', errorMessage: '' },
    ],
  };
}
