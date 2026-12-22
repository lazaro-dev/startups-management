import { Injectable } from '@angular/core';

import { CrudService } from '@/app/shared/crud/crud.service';
import { Agenda, AgendaRequest } from '../models/agenda.model';

@Injectable({
  providedIn: 'root',
})
export class AgendaService extends CrudService<Agenda, AgendaRequest> {
  protected readonly resource = 'agendas';
}
