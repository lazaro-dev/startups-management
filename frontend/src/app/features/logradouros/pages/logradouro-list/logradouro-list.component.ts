import { Component, inject } from '@angular/core';

import { bairroField } from '@/app/features/bairros/fields/bairro.field';
import { cidadeField } from '@/app/features/cidades/fields/cidade.field';
import { estadoField } from '@/app/features/estados/fields/estado.field';
import { TipoLogradouroService } from '@/app/features/tipos-logradouro/services/tipo-logradouro.service';
import { CrudPageComponent } from '@/app/shared/components/crud-page/crud-page.component';
import { CrudConfig } from '@/app/shared/crud/crud.model';
import { applyMask } from '@/app/shared/masks/mask';
import { Logradouro, LogradouroRequest } from '../../models/logradouro.model';
import { LogradouroService } from '../../services/logradouro.service';

@Component({
  selector: 'app-logradouro-list',
  standalone: true,
  imports: [CrudPageComponent],
  template: `<ui-crud-page [config]="config" [service]="service" />`,
})
export class LogradouroListComponent {
  readonly service = inject(LogradouroService);

  private readonly tipoService = inject(TipoLogradouroService);

  readonly config: CrudConfig<Logradouro, LogradouroRequest> = {
    title: 'Logradouros',
    description: 'Ruas, avenidas e demais logradouros, identificados pelo CEP.',
    icon: '⇢',
    createLabel: 'Novo Logradouro',
    editLabel: 'Editar Logradouro',
    searchPlaceholder: 'Pesquisar por CEP, nome, bairro ou cidade...',
    rowKey: 'cep',
    getId: (logradouro) => logradouro.cep,
    columns: [
      { title: 'CEP', key: 'cep', styles: 'w-28', value: ({ cep }) => applyMask(cep, 'cep') },
      {
        title: 'Logradouro',
        key: 'description',
        value: ({ typeDescription, description }) => `${typeDescription} ${description}`,
      },
      { title: 'Bairro', key: 'districtDescription' },
      {
        title: 'Cidade',
        key: 'cityDescription',
        value: ({ cityDescription, uf }) => `${cityDescription}/${uf}`,
      },
    ],
    fields: [
      {
        key: 'cep',
        label: 'CEP',
        mask: 'cep',
        errorMessage: 'Informe um CEP com 8 dígitos.',
        placeholder: '00000-000',
        required: true,
        pattern: /^\d{8}$/,
        readonlyOnEdit: true,
      },
      {
        key: 'typeCode',
        label: 'Tipo',
        type: 'select',
        labelKey: 'typeDescription',
        errorMessage: 'Selecione o tipo de logradouro.',
        required: true,
        loadOptions: (search) =>
          this.tipoService.searchOptions(search, ({ code, description }) => ({
            value: code,
            label: description,
          })),
      },
      {
        key: 'description',
        label: 'Descrição',
        errorMessage: 'Informe uma descrição com até 50 caracteres.',
        placeholder: 'Ex.: Joaquim Nabuco',
        required: true,
        maxLength: 50,
      },
      estadoField(),
      cidadeField(),
      bairroField(),
    ],
  };
}
