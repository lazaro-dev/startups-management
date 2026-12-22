import { inject } from '@angular/core';

import { CrudField } from '@/app/shared/crud/crud.model';
import { applyMask } from '@/app/shared/masks/mask';
import { LogradouroService } from '../services/logradouro.service';

/** Campo de seleção de logradouro pelo CEP: rua, bairro e cidade vêm junto. */
export function logradouroField(): CrudField<{ cep: string }> {
  const service = inject(LogradouroService);

  return {
    key: 'cep',
    label: 'Logradouro (CEP)',
    type: 'select',
    labelKey: 'street',
    required: true,
    errorMessage: 'Selecione o logradouro.',
    hint: 'Pesquise pelo CEP ou pelo nome da rua.',
    loadOptions: (search) =>
      service.searchOptions(search, (logradouro) => ({
        value: logradouro.cep,
        label:
          `${applyMask(logradouro.cep, 'cep')} - ${logradouro.typeDescription} ${logradouro.description}` +
          ` (${logradouro.districtDescription}, ${logradouro.cityDescription}/${logradouro.uf})`,
      })),
  };
}
