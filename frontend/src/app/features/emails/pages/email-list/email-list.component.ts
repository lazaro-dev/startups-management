import { Component, inject } from '@angular/core';

import { entidadeField } from '@/app/features/entidades/fields/entidade.field';
import { CrudPageComponent } from '@/app/shared/components/crud-page/crud-page.component';
import { CrudConfig } from '@/app/shared/crud/crud.model';
import { Email, EmailRequest } from '../../models/email.model';
import { EmailService } from '../../services/email.service';

@Component({
  selector: 'app-email-list',
  standalone: true,
  imports: [CrudPageComponent],
  template: `<ui-crud-page [config]="config" [service]="service" />`,
})
export class EmailListComponent {
  readonly service = inject(EmailService);

  readonly config: CrudConfig<Email, EmailRequest> = {
    title: 'E-mails',
    description: 'E-mails das entidades.',
    icon: '@',
    createLabel: 'Novo E-mail',
    editLabel: 'Editar E-mail',
    searchPlaceholder: 'Pesquisar por entidade ou e-mail...',
    rowKey: 'id',
    getId: (email) => email.id,
    columns: [
      { title: 'Entidade', key: 'entityName' },
      { title: 'Cód.', key: 'code', styles: 'w-16' },
      { title: 'E-mail', key: 'address' },
    ],
    fields: [
      {
        ...entidadeField('entityCode', { label: 'Entidade', labelKey: 'entityName' }),
        readonlyOnEdit: true,
      },
      {
        key: 'address',
        label: 'E-mail',
        errorMessage: 'Informe um e-mail válido com até 50 caracteres.',
        pattern: /^[^@\s]+@[^@\s]+\.[^@\s]+$/,
        placeholder: 'nome@exemplo.com',
        required: true,
        maxLength: 50,
      },
    ],
  };
}
