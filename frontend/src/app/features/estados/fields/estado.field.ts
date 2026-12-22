import { inject } from '@angular/core';

import { CrudField } from '@/app/shared/crud/crud.model';
import { EstadoService } from '../services/estado.service';

/** Campo de seleção de estado. Deve ser chamado em um contexto de injeção. */
export function estadoField(): CrudField<{ uf: string }> {
  const service = inject(EstadoService);

  return {
    key: 'uf',
    label: 'Estado',
    type: 'select',
    required: true,
    errorMessage: 'Selecione o estado.',
    loadOptions: (search) =>
      service.searchOptions(search, ({ uf, description }) => ({
        value: uf,
        label: `${uf} - ${description}`,
      })),
  };
}
