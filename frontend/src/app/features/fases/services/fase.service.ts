import { Injectable } from '@angular/core';

import { Fase, FaseRequest } from '@/app/features/fases/models/fase.model';
import { CrudService } from '@/app/shared/crud/crud.service';

@Injectable({
  providedIn: 'root',
})
export class FaseService extends CrudService<Fase, FaseRequest> {
  protected readonly resource = 'fases';
}
