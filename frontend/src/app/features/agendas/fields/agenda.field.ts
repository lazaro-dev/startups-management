import { inject } from '@angular/core';

import { CrudField } from '@/app/shared/crud/crud.model';
import { AgendaService } from '../services/agenda.service';

export function agendaField(): CrudField<{ agendaCode: number }> {
  const service = inject(AgendaService);

  return {
    key: 'agendaCode',
    label: 'Agenda',
    type: 'select',
    labelKey: 'agendaDescription',
    required: true,
    errorMessage: 'Selecione a agenda.',
    loadOptions: (search) =>
      service.searchOptions(search, ({ code, description, solutionDescription }) => ({
        value: code,
        label: `${code} - ${description} (${solutionDescription})`,
      })),
  };
}
