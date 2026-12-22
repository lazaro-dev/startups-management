import { Lookup } from '@/app/shared/crud/lookup.model';

export interface Solicitacao extends Lookup {
  startupCode: number;
  startupName: string;
  projectCode: number;
  projectDescription: string;
  /** Data e hora ISO. */
  date: string;
  notes: string | null;
  attendanceCount: number;
  /** Campo calculado: Atendida ou Pendente. */
  status: 'Atendida' | 'Pendente';
}

export type SolicitacaoRequest = Pick<
  Solicitacao,
  'description' | 'startupCode' | 'projectCode' | 'date' | 'notes'
>;
