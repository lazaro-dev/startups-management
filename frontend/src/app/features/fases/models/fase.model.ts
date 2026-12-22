import { Lookup } from '@/app/shared/crud/lookup.model';

export interface Fase extends Lookup {
  position: number;
  criteria: string | null;
}

export type FaseRequest = Omit<Fase, 'code'>;
