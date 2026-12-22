import { HttpClient } from '@angular/common/http';
import { inject } from '@angular/core';
import { Observable, map } from 'rxjs';

import { API_URL } from '@/app/core/config/api.config';
import { PaginatedData } from '@/app/shared/components/data-table/table-column.model';
import { SelectOption } from '@/app/shared/components/select/select.model';
import { CrudId, CrudSearch } from './crud.model';

const MAX_OPTIONS = 20;

export abstract class CrudService<T, R> {
  protected readonly http = inject(HttpClient);

  /** recurso na API. Ex.: `estados`. */
  protected abstract readonly resource: string;

  search({ search, page, size, filters }: CrudSearch): Observable<PaginatedData<T>> {
    return this.http.get<PaginatedData<T>>(this.url(), {
      params: { ...filters, search, page, size },
    });
  }

  /** Registros como opções de um campo `select`; os demais aparecem conforme o usuário pesquisa. */
  searchOptions(
    search: string,
    toOption: (item: T) => SelectOption,
    filters?: CrudSearch['filters'],
  ): Observable<SelectOption[]> {
    return this.search({ search, page: 1, size: MAX_OPTIONS, filters }).pipe(
      map(({ content }) => content.map(toOption)),
    );
  }

  findById(id: CrudId): Observable<T> {
    return this.http.get<T>(this.url(id));
  }

  create(request: R): Observable<T> {
    return this.http.post<T>(this.url(), request);
  }

  update(id: CrudId, request: R): Observable<T> {
    return this.http.put<T>(this.url(id), request);
  }

  delete(id: CrudId): Observable<void> {
    return this.http.delete<void>(this.url(id));
  }

  /** Envia a imagem do registro. Ex.: `PUT /entidades/1/foto`. */
  saveImage(id: CrudId, path: string, file: File): Observable<void> {
    const body = new FormData();
    body.append('file', file);

    return this.http.put<void>(`${this.url(id)}/${path}`, body);
  }

  deleteImage(id: CrudId, path: string): Observable<void> {
    return this.http.delete<void>(`${this.url(id)}/${path}`);
  }

  protected url(id?: CrudId): string {
    const base = `${API_URL}/${this.resource}`;

    return id === undefined ? base : `${base}/${encodeURIComponent(id)}`;
  }
}
