export interface Historico {
  code: number;
  startupCode: number;
  startupName: string;
  projectCode: number;
  projectDescription: string;
  /** Data e hora ISO. */
  date: string;
  phaseCode: number;
  phaseDescription: string;
  notes: string | null;
  analystCode: number | null;
  analystName: string | null;
}

export type HistoricoRequest = Pick<
  Historico,
  'startupCode' | 'projectCode' | 'date' | 'phaseCode' | 'notes' | 'analystCode'
>;
