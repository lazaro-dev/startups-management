import { Injectable } from '@angular/core';

import { CrudService } from '@/app/shared/crud/crud.service';
import { Email, EmailRequest } from '../models/email.model';

@Injectable({
  providedIn: 'root',
})
export class EmailService extends CrudService<Email, EmailRequest> {
  protected readonly resource = 'emails';
}
