export interface Endereco {
  /** Chave completa, usada na URL. Ex.: `2-1`. */
  id: string;
  entityCode: number;
  entityName: string;
  /** Sequencial dentro da entidade. */
  code: number;
  description: string;
  cep: string;
  /** Tipo + nome do logradouro. Ex.: `Rua Joaquim Nabuco`. */
  street: string;
  number: string | null;
  complement: string | null;
  district: string;
  city: string;
  uf: string;
  notes: string | null;
  /** Campo calculado: endereço por extenso. */
  fullAddress: string;
  /** Campo calculado: quantidade de contatos. */
  contactCount: number;
}

export type EnderecoRequest = Pick<
  Endereco,
  'entityCode' | 'description' | 'cep' | 'number' | 'complement' | 'notes'
>;
