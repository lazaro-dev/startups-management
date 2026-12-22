import { Injectable } from '@angular/core';

import { CrudService } from '@/app/shared/crud/crud.service';
import { Atendimento, AtendimentoRequest } from '../models/atendimento.model';

@Injectable({
  providedIn: 'root',
})
export class AtendimentoService extends CrudService<Atendimento, AtendimentoRequest> {
  protected readonly resource = 'atendimentos';
}
