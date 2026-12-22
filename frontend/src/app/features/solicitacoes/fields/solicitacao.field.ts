import { inject } from '@angular/core';

import { CrudField } from '@/app/shared/crud/crud.model';
import { SolicitacaoService } from '../services/solicitacao.service';

export function solicitacaoField(): CrudField<{ requestCode: number }> {
  const service = inject(SolicitacaoService);

  return {
    key: 'requestCode',
    label: 'Solicitação',
    type: 'select',
    labelKey: 'requestDescription',
    required: true,
    errorMessage: 'Selecione a solicitação.',
    loadOptions: (search) =>
      service.searchOptions(search, ({ code, description, startupName }) => ({
        value: code,
        label: `${code} - ${description} (${startupName})`,
      })),
  };
}
