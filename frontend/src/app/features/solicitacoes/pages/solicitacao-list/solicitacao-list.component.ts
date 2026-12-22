import { Component, inject } from '@angular/core';

import { GESTAO, PAPEL } from '@/app/core/auth/models/papel';
import { AuthStateService } from '@/app/core/auth/services/auth-state.service';
import { entidadeField } from '@/app/features/entidades/fields/entidade.field';
import { projetoField } from '@/app/features/projetos/fields/projeto.field';
import { CrudPageComponent } from '@/app/shared/components/crud-page/crud-page.component';
import { CrudConfig } from '@/app/shared/crud/crud.model';
import { formatDate } from '@/app/shared/format/date';
import { Solicitacao, SolicitacaoRequest } from '../../models/solicitacao.model';
import { SolicitacaoService } from '../../services/solicitacao.service';

@Component({
  selector: 'app-solicitacao-list',
  standalone: true,
  imports: [CrudPageComponent],
  template: `<ui-crud-page [config]="config" [service]="service" [readOnly]="readOnly" />`,
})
export class SolicitacaoListComponent {
  readonly service = inject(SolicitacaoService);
  readonly readOnly = !inject(AuthStateService).hasRole(GESTAO);

  readonly config: CrudConfig<Solicitacao, SolicitacaoRequest> = {
    title: 'Solicitações',
    description: 'Pedidos de suporte das startups. Ficam atendidas quando recebem um atendimento.',
    icon: '✉',
    createLabel: 'Nova Solicitação',
    editLabel: 'Editar Solicitação',
    searchPlaceholder: 'Pesquisar por código, solicitação, startup ou projeto...',
    rowKey: 'code',
    getId: (solicitacao) => solicitacao.code,
    columns: [
      { title: 'Cód.', key: 'code', styles: 'w-16' },
      { title: 'Data', key: 'date', styles: 'w-40', value: ({ date }) => formatDate(date, true) },
      { title: 'Solicitação', key: 'description' },
      { title: 'Startup', key: 'startupName' },
      { title: 'Projeto', key: 'projectDescription' },
      { title: 'Situação', key: 'status', styles: 'w-28' },
      { title: 'Atendimentos', key: 'attendanceCount', styles: 'w-28' },
    ],
    fields: [
      {
        key: 'description',
        label: 'Descrição',
        errorMessage: 'Informe uma descrição com até 30 caracteres.',
        required: true,
        maxLength: 30,
      },
      entidadeField('startupCode', {
        label: 'Startup',
        labelKey: 'startupName',
        relation: PAPEL.STARTUP,
      }),
      projetoField(),
      {
        key: 'date',
        label: 'Data e hora',
        type: 'datetime',
        errorMessage: 'Informe uma data válida.',
        hint: 'Vazio usa o momento atual.',
      },
      { key: 'notes', label: 'Observações', type: 'memo', errorMessage: '' },
    ],
  };
}
