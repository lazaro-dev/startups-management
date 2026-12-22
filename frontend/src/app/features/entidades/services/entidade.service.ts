import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { API_URL } from '@/app/core/config/api.config';
import { CrudService } from '@/app/shared/crud/crud.service';
import {
  Entidade,
  EntidadeRelacao,
  EntidadeRelacaoRequest,
  EntidadeRequest,
} from '../models/entidade.model';

@Injectable({
  providedIn: 'root',
})
export class EntidadeService extends CrudService<Entidade, EntidadeRequest> {
  protected readonly resource = 'entidades';

  photoUrl(entidade: Entidade): string | null {
    return entidade.hasPhoto ? `${API_URL}/entidades/${entidade.code}/foto` : null;
  }

  findRoles(code: number): Observable<EntidadeRelacao[]> {
    return this.http.get<EntidadeRelacao[]>(this.rolesUrl(code));
  }

  /** Atribui o papel, ou reativa um papel cancelado. */
  addRole(code: number, request: EntidadeRelacaoRequest): Observable<EntidadeRelacao> {
    return this.http.post<EntidadeRelacao>(this.rolesUrl(code), request);
  }

  /** Cancela o papel; o registro continua no histórico. */
  cancelRole(code: number, relationCode: number): Observable<void> {
    return this.http.delete<void>(`${this.rolesUrl(code)}/${relationCode}`);
  }

  private rolesUrl(code: number): string {
    return `${this.url(code)}/relacoes`;
  }
}
