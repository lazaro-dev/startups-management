export type TipoContato = 'F' | 'W' | 'X' | 'M';

export interface Contato {
  /** Chave completa, usada na URL. Ex.: `2-1-1`. */
  id: string;
  entityCode: number;
  entityName: string;
  addressCode: number;
  addressDescription: string;
  code: number;
  description: string;
  /** Só dígitos: DDD + número. */
  number: string;
  type: TipoContato;
  typeLabel: string;
  obs: string | null;
  notes: string | null;
}

export type ContatoRequest = Pick<
  Contato,
  'entityCode' | 'addressCode' | 'description' | 'number' | 'type' | 'obs' | 'notes'
>;
