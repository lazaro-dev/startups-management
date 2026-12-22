import { Injectable } from '@angular/core';

import { CrudService } from '@/app/shared/crud/crud.service';
import { Solicitacao, SolicitacaoRequest } from '../models/solicitacao.model';

@Injectable({
  providedIn: 'root',
})
export class SolicitacaoService extends CrudService<Solicitacao, SolicitacaoRequest> {
  protected readonly resource = 'solicitacoes';
}
