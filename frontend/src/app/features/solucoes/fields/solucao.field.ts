import { inject } from '@angular/core';

import { CrudField } from '@/app/shared/crud/crud.model';
import { SolucaoService } from '../services/solucao.service';

export function solucaoField(): CrudField<{ solutionCode: number }> {
  const service = inject(SolucaoService);

  return {
    key: 'solutionCode',
    label: 'Solução',
    type: 'select',
    labelKey: 'solutionDescription',
    required: true,
    errorMessage: 'Selecione a solução.',
    loadOptions: (search) =>
      service.searchOptions(search, ({ code, description }) => ({
        value: code,
        label: description,
      })),
  };
}
