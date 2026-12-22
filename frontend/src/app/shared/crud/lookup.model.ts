import { CrudConfig, CrudField } from './crud.model';

/** Cadastro básico: código e descrição. */
export interface Lookup {
  code: number;
  description: string;
}

export type LookupRequest = Omit<Lookup, 'code'>;

type LookupTexts = Pick<
  CrudConfig<Lookup, LookupRequest>,
  'title' | 'description' | 'icon' | 'createLabel' | 'editLabel'
>;

/** Configuração padrão dos cadastros básicos. Colunas e campos próprios entram depois dos comuns. */
export function createLookupConfig<T extends Lookup, R extends LookupRequest>(
  texts: LookupTexts,
  options: {
    descriptionMaxLength: number;
    columns?: CrudConfig<T, R>['columns'];
    fields?: CrudField<R>[];
  },
): CrudConfig<T, R> {
  return {
    ...texts,
    searchPlaceholder: 'Pesquisar por código ou descrição...',
    rowKey: 'code',
    getId: (item) => item.code,
    columns: [
      { title: 'Código', key: 'code', styles: 'w-28' },
      { title: 'Descrição', key: 'description' },
      ...(options.columns ?? []),
    ],
    fields: [
      {
        key: 'description',
        label: 'Descrição',
        errorMessage: `Informe uma descrição com até ${options.descriptionMaxLength} caracteres.`,
        required: true,
        maxLength: options.descriptionMaxLength,
      },
      ...(options.fields ?? []),
    ],
  };
}
