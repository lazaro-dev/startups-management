import { inject } from '@angular/core';

import { CrudField } from '@/app/shared/crud/crud.model';
import { EnderecoService } from '../services/endereco.service';

/** Campo de seleção de endereço, usado depois do campo da entidade (`entityCode`). */
export function enderecoField(): CrudField<{ entityCode: number; addressCode: number }> {
  const service = inject(EnderecoService);

  return {
    key: 'addressCode',
    label: 'Endereço',
    type: 'select',
    dependsOn: 'entityCode',
    labelKey: 'addressDescription',
    required: true,
    errorMessage: 'Selecione o endereço.',
    loadOptions: (search, { entityCode }) =>
      service.searchOptions(
        search,
        ({ code, description, fullAddress }) => ({
          value: code,
          label: `${code} - ${description}: ${fullAddress}`,
        }),
        { entityCode },
      ),
  };
}
