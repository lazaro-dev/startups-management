import { Component, inject } from '@angular/core';

import { enderecoField } from '@/app/features/enderecos/fields/endereco.field';
import { entidadeField } from '@/app/features/entidades/fields/entidade.field';
import { CrudPageComponent } from '@/app/shared/components/crud-page/crud-page.component';
import { CrudConfig } from '@/app/shared/crud/crud.model';
import { applyMask } from '@/app/shared/masks/mask';
import { Contato, ContatoRequest } from '../../models/contato.model';
import { ContatoService } from '../../services/contato.service';

@Component({
  selector: 'app-contato-list',
  standalone: true,
  imports: [CrudPageComponent],
  template: `<ui-crud-page [config]="config" [service]="service" />`,
})
export class ContatoListComponent {
  readonly service = inject(ContatoService);

  readonly config: CrudConfig<Contato, ContatoRequest> = {
    title: 'Contatos',
    description: 'Telefones de cada endereço das entidades.',
    icon: '☏',
    createLabel: 'Novo Contato',
    editLabel: 'Editar Contato',
    searchPlaceholder: 'Pesquisar por entidade, endereço, descrição ou número...',
    rowKey: 'id',
    getId: (contato) => contato.id,
    columns: [
      { title: 'Entidade', key: 'entityName' },
      { title: 'Endereço', key: 'addressDescription' },
      { title: 'Descrição', key: 'description' },
      {
        title: 'Número',
        key: 'number',
        styles: 'w-40',
        value: ({ number }) => applyMask(number, 'telefone'),
      },
      { title: 'Tipo', key: 'typeLabel', styles: 'w-28' },
    ],
    fields: [
      // Entidade e endereço fazem parte do código do contato.
      {
        ...entidadeField('entityCode', { label: 'Entidade', labelKey: 'entityName' }),
        readonlyOnEdit: true,
      },
      { ...enderecoField(), readonlyOnEdit: true },
      {
        key: 'description',
        label: 'Descrição',
        errorMessage: 'Informe uma descrição com até 30 caracteres.',
        placeholder: 'Ex.: Telefone Principal',
        required: true,
        maxLength: 30,
      },
      {
        key: 'number',
        label: 'Número',
        mask: 'telefone',
        errorMessage: 'Informe o DDD e o número (10 ou 11 dígitos).',
        pattern: /^\d{10,11}$/,
        placeholder: '(00) 00000-0000',
        required: true,
      },
      {
        key: 'type',
        label: 'Tipo',
        type: 'select',
        errorMessage: 'Selecione o tipo.',
        required: true,
        options: [
          { value: 'F', label: 'Fone' },
          { value: 'W', label: 'WhatsApp' },
          { value: 'X', label: 'Fax' },
          { value: 'M', label: 'Modem' },
        ],
      },
      { key: 'obs', label: 'Observação', errorMessage: 'Use até 100 caracteres.', maxLength: 100 },
      { key: 'notes', label: 'Observações detalhadas', type: 'memo', errorMessage: '' },
    ],
  };
}
