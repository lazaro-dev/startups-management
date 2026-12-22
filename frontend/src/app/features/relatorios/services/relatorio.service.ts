import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { API_URL } from '@/app/core/config/api.config';
import { Relatorio } from '../models/relatorio.model';

@Injectable({ providedIn: 'root' })
export class RelatorioService {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/relatorios`;

  findAll(): Observable<Relatorio[]> {
    return this.http.get<Relatorio[]>(this.url);
  }

  /** O PDF vem pelo HttpClient (e não por um link) para levar o token do login. */
  pdf(id: string): Observable<Blob> {
    return this.http.get(`${this.url}/${encodeURIComponent(id)}/pdf`, { responseType: 'blob' });
  }
}
