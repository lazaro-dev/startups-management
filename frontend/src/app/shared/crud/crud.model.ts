import { Observable } from 'rxjs';

import { TableColumn } from '@/app/shared/components/data-table/table-column.model';
import { SelectOption } from '@/app/shared/components/select/select.model';
import { MaskName } from '@/app/shared/masks/mask';

export type CrudId = string | number;

export interface CrudSearch {
  search: string;
  page: number;
  size: number;
  /** Filtros exatos aceitos pelo recurso. Ex.: `{ uf: 'PE' }` em cidades. */
  filters?: Record<string, string | number>;
}

/** Valores atuais do formulário, pela chave do campo. */
export type CrudFormValues = Record<string, string | number>;

/** Campo do formulário de cadastro. */
export interface CrudField<R> {
  key: keyof R & string;
  label: string;
  /**
   * `text` por padrão. `number` aceita inteiros e envia um número à API; `memo` é texto longo;
   * `date` envia `AAAA-MM-DD` e `datetime`, `AAAA-MM-DDTHH:mm`; `password` esconde o que é digitado;
   * `select` exige `options` (lista fixa) ou `loadOptions` (da API).
   */
  type?: 'text' | 'number' | 'memo' | 'date' | 'datetime' | 'password' | 'select';
  /** Mensagem exibida quando o valor é inválido. */
  errorMessage: string;
  required?: boolean;
  maxLength?: number;
  pattern?: RegExp;
  placeholder?: string;
  hint?: string;
  uppercase?: boolean;
  lettersOnly?: boolean;
  mask?: MaskName;
  /** Campo que identifica o registro: só pode ser preenchido na criação. */
  readonlyOnEdit?: boolean;
  /** Opções fixas do `select`. */
  options?: SelectOption[];
  /** Opções do `select` vindas da API. `values` permite filtrar pelo campo pai. */
  loadOptions?: (search: string, values: CrudFormValues) => Observable<SelectOption[]>;
  /** Atributo do registro com o texto da opção já gravada. Sem ele, mostra o próprio valor. */
  labelKey?: string;
  /** Campo pai: fica bloqueado até que ele seja preenchido e é limpo quando ele muda. */
  dependsOn?: keyof R & string;
  /** Exibe o campo só quando a condição é atendida; oculto, ele é enviado como `null`. */
  visibleWhen?: (values: CrudFormValues) => boolean;
}

/** Imagem do registro (ex.: foto), enviada à parte para `<recurso>/<id>/<path>`. */
export interface CrudImage<T> {
  label: string;
  /** Sub-recurso da imagem na API. Ex.: `foto`. */
  path: string;
  /** Endereço da imagem gravada, ou `null` se o registro não tiver. */
  url: (item: T) => string | null;
  hint?: string;
}

/** Ação extra em cada linha da listagem, ao lado de Editar e Excluir. */
export interface CrudRowAction<T> {
  label: string;
  run: (item: T) => void;
}

/** Descreve uma tela de cadastro para o `ui-crud-page`. */
export interface CrudConfig<T, R> {
  title: string;
  description: string;
  icon: string;
  createLabel: string;
  editLabel: string;
  searchPlaceholder: string;
  rowKey: keyof T & string;
  columns: TableColumn<T>[];
  fields: CrudField<R>[];
  getId: (item: T) => CrudId;
  image?: CrudImage<T>;
  rowActions?: CrudRowAction<T>[];
}

/**
 * O que o formulário envia ao salvar. `image` é a nova imagem, `null` para removê-la ou
 * `undefined` quando não mudou.
 */
export interface CrudFormResult<R> {
  request: R;
  image?: File | null;
}
