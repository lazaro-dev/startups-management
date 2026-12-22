export interface Email {
  /** Chave completa, usada na URL. Ex.: `13-01`. */
  id: string;
  entityCode: number;
  entityName: string;
  /** Dois caracteres, como no modelo (EMNCODG A2). */
  code: string;
  address: string;
}

export type EmailRequest = Pick<Email, 'entityCode' | 'address'>;
