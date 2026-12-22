import { Injectable } from '@angular/core';

import { CrudService } from '@/app/shared/crud/crud.service';
import { Historico, HistoricoRequest } from '../models/historico.model';

@Injectable({
  providedIn: 'root',
})
export class HistoricoService extends CrudService<Historico, HistoricoRequest> {
  protected readonly resource = 'historicos';
}
