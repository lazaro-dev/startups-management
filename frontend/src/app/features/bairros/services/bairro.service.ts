import { Injectable } from '@angular/core';

import { CrudService } from '@/app/shared/crud/crud.service';
import { Bairro, BairroRequest } from '../models/bairro.model';

@Injectable({
  providedIn: 'root',
})
export class BairroService extends CrudService<Bairro, BairroRequest> {
  protected readonly resource = 'bairros';
}
