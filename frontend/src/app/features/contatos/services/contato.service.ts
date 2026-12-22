import { Injectable } from '@angular/core';

import { CrudService } from '@/app/shared/crud/crud.service';
import { Contato, ContatoRequest } from '../models/contato.model';

@Injectable({
  providedIn: 'root',
})
export class ContatoService extends CrudService<Contato, ContatoRequest> {
  protected readonly resource = 'contatos';
}
