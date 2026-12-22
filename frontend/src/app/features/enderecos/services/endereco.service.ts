import { Injectable } from '@angular/core';

import { CrudService } from '@/app/shared/crud/crud.service';
import { Endereco, EnderecoRequest } from '../models/endereco.model';

@Injectable({
  providedIn: 'root',
})
export class EnderecoService extends CrudService<Endereco, EnderecoRequest> {
  protected readonly resource = 'enderecos';
}
