import { Injectable } from '@angular/core';

import { CrudService } from '@/app/shared/crud/crud.service';
import { Estado, EstadoRequest } from '../models/estado.model';

@Injectable({
  providedIn: 'root',
})
export class EstadoService extends CrudService<Estado, EstadoRequest> {
  protected readonly resource = 'estados';
}
