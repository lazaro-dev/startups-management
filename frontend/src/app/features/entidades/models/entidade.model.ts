export type TipoEntidade = 'F' | 'J';

export interface Entidade {
  code: number;
  /** Nome. */
  description: string;
  type: TipoEntidade;
  cpf: string | null;
  rg: string | null;
  cnpj: string | null;
  stateRegistration: string | null;
  corporateName: string | null;
  nickname: string | null;
  sex: 'M' | 'F' | null;
  /** `AAAA-MM-DD`. */
  birthDate: string | null;
  /** Calculada pela API a partir da data de nascimento. */
  age: number | null;
  createdAt: string;
  segmentCode: number | null;
  segmentDescription: string | null;
  hasPhoto: boolean;
  /** Papéis ativos, separados por vírgula. */
  activeRoles: string | null;
  /** Login de acesso; sem ele, a entidade não entra no sistema. A senha nunca vem da API. */
  login: string | null;
}

export type EntidadeRequest = Omit<
  Entidade,
  'code' | 'age' | 'createdAt' | 'segmentDescription' | 'hasPhoto' | 'activeRoles'
> & {
  /** Nova senha; vazia mantém a atual. */
  password: string | null;
};

/** Papel (RELACAO) de uma entidade. */
export interface EntidadeRelacao {
  relationCode: number;
  relationDescription: string;
  startDate: string;
  cancelDate: string | null;
  active: boolean;
  responsibleCode: number | null;
  responsibleName: string | null;
}

export interface EntidadeRelacaoRequest {
  relationCode: number;
  responsibleCode: number | null;
}
