import { Injectable } from '@angular/core';

import { RelacaoRequest } from '@/app/features/relacoes/models/relacao.model';
import { CrudService } from '@/app/shared/crud/crud.service';
import { Lookup } from '@/app/shared/crud/lookup.model';

@Injectable({
  providedIn: 'root',
})
export class RelacaoService extends CrudService<Lookup, RelacaoRequest> {
  protected readonly resource = 'relacoes';
}
