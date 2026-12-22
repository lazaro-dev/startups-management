import { Component, inject } from '@angular/core';

import { entidadeField } from '@/app/features/entidades/fields/entidade.field';
import { logradouroField } from '@/app/features/logradouros/fields/logradouro.field';
import { CrudPageComponent } from '@/app/shared/components/crud-page/crud-page.component';
import { CrudConfig } from '@/app/shared/crud/crud.model';
import { applyMask } from '@/app/shared/masks/mask';
import { Endereco, EnderecoRequest } from '../../models/endereco.model';
import { EnderecoService } from '../../services/endereco.service';

@Component({
  selector: 'app-endereco-list',
  standalone: true,
  imports: [CrudPageComponent],
  template: `<ui-crud-page [config]="config" [service]="service" />`,
})
export class EnderecoListComponent {
  readonly service = inject(EnderecoService);

  readonly config: CrudConfig<Endereco, EnderecoRequest> = {
    title: 'Endereços',
    description: 'Endereços das entidades. Rua, bairro e cidade vêm do CEP.',
    icon: '⌂',
    createLabel: 'Novo Endereço',
    editLabel: 'Editar Endereço',
    searchPlaceholder: 'Pesquisar por entidade, descrição, rua ou CEP...',
    rowKey: 'id',
    getId: (endereco) => endereco.id,
    columns: [
      { title: 'Entidade', key: 'entityName' },
      { title: 'Cód.', key: 'code', styles: 'w-16' },
      { title: 'Descrição', key: 'description' },
      { title: 'Endereço', key: 'fullAddress' },
      { title: 'CEP', key: 'cep', styles: 'w-28', value: ({ cep }) => applyMask(cep, 'cep') },
      { title: 'Contatos', key: 'contactCount', styles: 'w-24' },
    ],
    fields: [
      // A entidade faz parte do código do endereço, por isso não muda depois de criado.
      {
        ...entidadeField('entityCode', { label: 'Entidade', labelKey: 'entityName' }),
        readonlyOnEdit: true,
      },
      {
        key: 'description',
        label: 'Descrição',
        errorMessage: 'Informe uma descrição com até 50 caracteres.',
        placeholder: 'Ex.: Endereço Principal',
        required: true,
        maxLength: 50,
      },
      logradouroField(),
      { key: 'number', label: 'Número', errorMessage: 'Use até 10 caracteres.', maxLength: 10 },
      {
        key: 'complement',
        label: 'Complemento',
        errorMessage: 'Use até 100 caracteres.',
        maxLength: 100,
      },
      { key: 'notes', label: 'Observações', type: 'memo', errorMessage: '' },
    ],
  };
}
