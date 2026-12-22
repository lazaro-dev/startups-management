import { Component, inject } from '@angular/core';

import { GESTAO, PAPEL } from '@/app/core/auth/models/papel';
import { AuthStateService } from '@/app/core/auth/services/auth-state.service';
import { entidadeField } from '@/app/features/entidades/fields/entidade.field';
import { CrudPageComponent } from '@/app/shared/components/crud-page/crud-page.component';
import { CrudConfig } from '@/app/shared/crud/crud.model';
import { formatDate } from '@/app/shared/format/date';
import { Projeto, ProjetoRequest } from '../../models/projeto.model';
import { ProjetoService } from '../../services/projeto.service';

@Component({
  selector: 'app-projeto-list',
  standalone: true,
  imports: [CrudPageComponent],
  template: `<ui-crud-page [config]="config" [service]="service" [readOnly]="readOnly" />`,
})
export class ProjetoListComponent {
  readonly service = inject(ProjetoService);
  /** O analista consulta os projetos, mas só gerente e coordenador os alteram. */
  readonly readOnly = !inject(AuthStateService).hasRole(GESTAO);

  readonly config: CrudConfig<Projeto, ProjetoRequest> = {
    title: 'Projetos',
    description: 'Projetos das startups. A fase atual vem da avaliação mais recente do histórico.',
    icon: '▤',
    createLabel: 'Novo Projeto',
    editLabel: 'Editar Projeto',
    searchPlaceholder: 'Pesquisar por startup ou projeto...',
    rowKey: 'id',
    getId: (projeto) => projeto.id,
    columns: [
      { title: 'Startup', key: 'startupName' },
      { title: 'Cód.', key: 'code', styles: 'w-16' },
      { title: 'Projeto', key: 'description' },
      { title: 'Segmento', key: 'segmentDescription', value: (p) => p.segmentDescription ?? '-' },
      { title: 'Início', key: 'date', styles: 'w-28', value: ({ date }) => formatDate(date) },
      {
        title: 'Fase atual',
        key: 'currentPhaseDescription',
        value: (p) => p.currentPhaseDescription ?? 'Sem avaliação',
      },
      { title: 'Avaliações', key: 'historyCount', styles: 'w-24' },
      { title: 'Solicitações', key: 'requestCount', styles: 'w-24' },
    ],
    fields: [
      // A startup faz parte do código do projeto, por isso não muda depois de criado.
      {
        ...entidadeField('startupCode', {
          label: 'Startup',
          labelKey: 'startupName',
          relation: PAPEL.STARTUP,
        }),
        readonlyOnEdit: true,
        hint: 'Só aparecem entidades com o papel Startup ativo.',
      },
      {
        key: 'description',
        label: 'Descrição',
        errorMessage: 'Informe uma descrição com até 30 caracteres.',
        required: true,
        maxLength: 30,
      },
      {
        key: 'date',
        label: 'Início',
        type: 'date',
        errorMessage: 'Informe uma data válida.',
        hint: 'Vazio usa a data de hoje.',
      },
      { key: 'notes', label: 'Observações', type: 'memo', errorMessage: '' },
    ],
  };
}
