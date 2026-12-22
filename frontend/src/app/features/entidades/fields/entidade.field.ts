import { inject } from '@angular/core';

import { CrudField } from '@/app/shared/crud/crud.model';
import { EntidadeService } from '../services/entidade.service';

interface EntidadeFieldOptions {
  label: string;
  /** Atributo do registro com o nome da entidade já gravada. */
  labelKey: string;
  /** Só as entidades com este papel ativo. Ex.: `PAPEL.STARTUP`. */
  relation?: number;
  required?: boolean;
}

/** Campo de seleção de entidade, opcionalmente restrito a um papel (startup, analista...). */
export function entidadeField<K extends string>(
  key: K,
  { label, labelKey, relation, required = true }: EntidadeFieldOptions,
): CrudField<Record<K, number | null>> {
  const service = inject(EntidadeService);

  return {
    key,
    label,
    type: 'select',
    labelKey,
    required,
    errorMessage: `Selecione ${label.toLowerCase()}.`,
    loadOptions: (search) =>
      service.searchOptions(
        search,
        ({ code, description }) => ({ value: code, label: `${code} - ${description}` }),
        relation ? { relation } : undefined,
      ),
  };
}
