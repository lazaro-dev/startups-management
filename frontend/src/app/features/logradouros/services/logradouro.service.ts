import { Injectable } from '@angular/core';

import { CrudService } from '@/app/shared/crud/crud.service';
import { Logradouro, LogradouroRequest } from '../models/logradouro.model';

@Injectable({
  providedIn: 'root',
})
export class LogradouroService extends CrudService<Logradouro, LogradouroRequest> {
  protected readonly resource = 'logradouros';
}
