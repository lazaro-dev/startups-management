import { Lookup } from '@/app/shared/crud/lookup.model';

export interface Agenda extends Lookup {
  solutionCode: number;
  solutionDescription: string;
  startDate: string | null;
  endDate: string | null;
  notes: string | null;
  /** Campo calculado pelo período: Prevista, Em andamento, Encerrada ou Sem data. */
  status: string;
  attendanceCount: number;
}

export type AgendaRequest = Pick<
  Agenda,
  'description' | 'solutionCode' | 'startDate' | 'endDate' | 'notes'
>;
