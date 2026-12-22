import { Injectable } from '@angular/core';

import { CrudService } from '@/app/shared/crud/crud.service';
import { Projeto, ProjetoRequest } from '../models/projeto.model';

@Injectable({
  providedIn: 'root',
})
export class ProjetoService extends CrudService<Projeto, ProjetoRequest> {
  protected readonly resource = 'projetos';
}
