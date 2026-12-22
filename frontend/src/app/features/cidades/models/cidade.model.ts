export interface Cidade {
  /** Chave completa, usada na URL. Ex.: `PE-1`. */
  id: string;
  uf: string;
  /** Sequencial dentro do estado. */
  code: number;
  description: string;
  districtCount: number;
}

export type CidadeRequest = Pick<Cidade, 'uf' | 'description'>;
