export interface Projeto {
  /** Chave completa, usada na URL. Ex.: `10-1`. */
  id: string;
  startupCode: number;
  startupName: string;
  segmentDescription: string | null;
  /** Sequencial dentro da startup. */
  code: number;
  description: string;
  /** `AAAA-MM-DD`. */
  date: string;
  notes: string | null;
  /** Campos calculados: fase do histórico mais recente. */
  currentPhaseCode: number | null;
  currentPhaseDescription: string | null;
  historyCount: number;
  requestCount: number;
}

export type ProjetoRequest = Pick<Projeto, 'startupCode' | 'description' | 'date' | 'notes'>;
