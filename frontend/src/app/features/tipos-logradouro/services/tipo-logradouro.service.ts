import { Injectable } from '@angular/core';

import { CrudService } from '@/app/shared/crud/crud.service';
import { Lookup, LookupRequest } from '@/app/shared/crud/lookup.model';

@Injectable({
  providedIn: 'root',
})
export class TipoLogradouroService extends CrudService<Lookup, LookupRequest> {
  protected readonly resource = 'tipos-logradouro';
}
