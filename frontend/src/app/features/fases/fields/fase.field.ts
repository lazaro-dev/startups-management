import { inject } from '@angular/core';

import { CrudField } from '@/app/shared/crud/crud.model';
import { FaseService } from '../services/fase.service';

/** Campo de seleção de fase, na ordem de evolução do projeto. */
export function faseField(): CrudField<{ phaseCode: number }> {
  const service = inject(FaseService);

  return {
    key: 'phaseCode',
    label: 'Fase',
    type: 'select',
    labelKey: 'phaseDescription',
    required: true,
    errorMessage: 'Selecione a fase.',
    loadOptions: (search) =>
      service.searchOptions(search, ({ code, description, position }) => ({
        value: code,
        label: `${position}. ${description}`,
      })),
  };
}
