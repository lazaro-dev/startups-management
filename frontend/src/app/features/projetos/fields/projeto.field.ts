import { inject } from '@angular/core';

import { CrudField } from '@/app/shared/crud/crud.model';
import { ProjetoService } from '../services/projeto.service';

/** Campo de seleção de projeto, usado depois do campo da startup (`startupCode`). */
export function projetoField(): CrudField<{ startupCode: number; projectCode: number }> {
  const service = inject(ProjetoService);

  return {
    key: 'projectCode',
    label: 'Projeto',
    type: 'select',
    dependsOn: 'startupCode',
    labelKey: 'projectDescription',
    required: true,
    errorMessage: 'Selecione o projeto.',
    loadOptions: (search, { startupCode }) =>
      service.searchOptions(
        search,
        ({ code, description }) => ({ value: code, label: `${code} - ${description}` }),
        { startupCode },
      ),
  };
}
