import { inject } from '@angular/core';

import { CrudField } from '@/app/shared/crud/crud.model';
import { CidadeService } from '../services/cidade.service';

/** Campo de seleção de cidade, usado depois do `estadoField`. */
export function cidadeField(): CrudField<{ uf: string; cityCode: number }> {
  const service = inject(CidadeService);

  return {
    key: 'cityCode',
    label: 'Cidade',
    type: 'select',
    dependsOn: 'uf',
    labelKey: 'cityDescription',
    required: true,
    errorMessage: 'Selecione a cidade.',
    loadOptions: (search, { uf }) =>
      service.searchOptions(
        search,
        ({ code, description }) => ({ value: code, label: description }),
        { uf },
      ),
  };
}
