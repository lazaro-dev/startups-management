import { Component, inject } from '@angular/core';

import { PAPEL } from '@/app/core/auth/models/papel';
import { entidadeField } from '@/app/features/entidades/fields/entidade.field';
import { faseField } from '@/app/features/fases/fields/fase.field';
import { projetoField } from '@/app/features/projetos/fields/projeto.field';
import { CrudPageComponent } from '@/app/shared/components/crud-page/crud-page.component';
import { CrudConfig } from '@/app/shared/crud/crud.model';
import { formatDate } from '@/app/shared/format/date';
import { Historico, HistoricoRequest } from '../../models/historico.model';
import { HistoricoService } from '../../services/historico.service';

@Component({
  selector: 'app-historico-list',
  standalone: true,
  imports: [CrudPageComponent],
  template: `<ui-crud-page [config]="config" [service]="service" />`,
})
export class HistoricoListComponent {
  readonly service = inject(HistoricoService);

  readonly config: CrudConfig<Historico, HistoricoRequest> = {
    title: 'Histórico',
    description: 'Avaliações dos projetos ao longo das fases. A mais recente define a fase atual.',
    icon: '⟳',
    createLabel: 'Nova Avaliação',
    editLabel: 'Editar Avaliação',
    searchPlaceholder: 'Pesquisar por startup, projeto, fase ou observação...',
    rowKey: 'code',
    getId: (historico) => historico.code,
    columns: [
      { title: 'Data', key: 'date', styles: 'w-40', value: ({ date }) => formatDate(date, true) },
      { title: 'Startup', key: 'startupName' },
      { title: 'Projeto', key: 'projectDescription' },
      { title: 'Fase', key: 'phaseDescription' },
      { title: 'Analista', key: 'analystName', value: (h) => h.analystName ?? '-' },
      { title: 'Observação', key: 'notes', value: (h) => h.notes ?? '' },
    ],
    fields: [
      entidadeField('startupCode', {
        label: 'Startup',
        labelKey: 'startupName',
        relation: PAPEL.STARTUP,
      }),
      projetoField(),
      faseField(),
      {
        key: 'date',
        label: 'Data e hora',
        type: 'datetime',
        errorMessage: 'Informe uma data válida.',
        hint: 'Vazio usa o momento atual.',
      },
      entidadeField('analystCode', {
        label: 'Analista',
        labelKey: 'analystName',
        relation: PAPEL.ANALISTA,
        required: false,
      }),
      { key: 'notes', label: 'Observações', type: 'memo', errorMessage: '' },
    ],
  };
}
