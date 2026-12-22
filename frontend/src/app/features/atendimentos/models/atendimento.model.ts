/** Atendimento de uma solicitação por uma agenda (AGENDASOLICITACAO). */
export interface Atendimento {
  /** Chave completa, usada na URL. Ex.: `2-1`. */
  id: string;
  requestCode: number;
  requestDescription: string;
  startupName: string;
  projectDescription: string;
  code: number;
  agendaCode: number;
  agendaDescription: string;
  solutionDescription: string;
  analystCode: number;
  analystName: string;
  result: string | null;
  date: string;
}

export type AtendimentoRequest = Pick<
  Atendimento,
  'requestCode' | 'agendaCode' | 'analystCode' | 'result' | 'date'
>;
