import { inject } from '@angular/core';

import { CrudField } from '@/app/shared/crud/crud.model';
import { BairroService } from '../services/bairro.service';

/** Campo de seleção de bairro, usado depois do `estadoField` e do `cidadeField`. */
export function bairroField(): CrudField<{ cityCode: number; districtCode: number }> {
  const service = inject(BairroService);

  return {
    key: 'districtCode',
    label: 'Bairro',
    type: 'select',
    dependsOn: 'cityCode',
    labelKey: 'districtDescription',
    required: true,
    errorMessage: 'Selecione o bairro.',
    loadOptions: (search, { uf, cityCode }) =>
      service.searchOptions(
        search,
        ({ code, description }) => ({ value: code, label: description }),
        { uf, cityCode },
      ),
  };
}
