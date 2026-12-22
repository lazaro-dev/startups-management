export interface Bairro {
  /** Chave completa, usada na URL. Ex.: `PE-1-3`. */
  id: string;
  uf: string;
  cityCode: number;
  cityDescription: string;
  /** Sequencial dentro da cidade. */
  code: number;
  description: string;
}

export type BairroRequest = Pick<Bairro, 'uf' | 'cityCode' | 'description'>;
