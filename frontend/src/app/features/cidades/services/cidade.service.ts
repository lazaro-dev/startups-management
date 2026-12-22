import { Injectable } from '@angular/core';

import { CrudService } from '@/app/shared/crud/crud.service';
import { Cidade, CidadeRequest } from '../models/cidade.model';

@Injectable({
  providedIn: 'root',
})
export class CidadeService extends CrudService<Cidade, CidadeRequest> {
  protected readonly resource = 'cidades';
}
