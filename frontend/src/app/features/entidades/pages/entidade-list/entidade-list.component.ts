import { Component, inject, signal, viewChild } from '@angular/core';

import { SegmentoService } from '@/app/features/segmentos/services/segmento.service';
import { CrudPageComponent } from '@/app/shared/components/crud-page/crud-page.component';
import { CrudConfig, CrudFormValues } from '@/app/shared/crud/crud.model';
import { applyMask } from '@/app/shared/masks/mask';
import { EntidadePapeisComponent } from '../../components/entidade-papeis/entidade-papeis.component';
import { Entidade, EntidadeRequest } from '../../models/entidade.model';
import { EntidadeService } from '../../services/entidade.service';

const isPerson = (values: CrudFormValues) => values['type'] === 'F';
const isCompany = (values: CrudFormValues) => values['type'] === 'J';
const hasLogin = (values: CrudFormValues) => String(values['login'] ?? '').trim() !== '';

@Component({
  selector: 'app-entidade-list',
  standalone: true,
  imports: [CrudPageComponent, EntidadePapeisComponent],
  template: `
    <ui-crud-page [config]="config" [service]="service" />

    @if (rolesOf(); as entidade) {
      <app-entidade-papeis [entidade]="entidade" (close)="closeRoles()" />
    }
  `,
})
export class EntidadeListComponent {
  readonly service = inject(EntidadeService);
  private readonly segmentoService = inject(SegmentoService);

  private readonly page = viewChild.required(CrudPageComponent);

  /** Entidade com o modal de papéis aberto. */
  readonly rolesOf = signal<Entidade | null>(null);

  readonly config: CrudConfig<Entidade, EntidadeRequest> = {
    title: 'Entidades',
    description:
      'Pessoas e organizações. O papel de cada uma (startup, usuário...) define o que ela é.',
    icon: '♙',
    createLabel: 'Nova Entidade',
    editLabel: 'Editar Entidade',
    searchPlaceholder: 'Pesquisar por nome, apelido, CPF ou CNPJ...',
    rowKey: 'code',
    getId: (entidade) => entidade.code,
    image: {
      label: 'Foto',
      path: 'foto',
      url: (entidade) => this.service.photoUrl(entidade),
      hint: 'JPEG, PNG ou WebP de até 2 MB.',
    },
    rowActions: [{ label: 'Papéis', run: (entidade) => this.rolesOf.set(entidade) }],
    columns: [
      { title: 'Código', key: 'code', styles: 'w-24' },
      {
        title: 'Nome',
        key: 'description',
        value: ({ description, nickname }) =>
          nickname ? `${description} (${nickname})` : description,
      },
      {
        title: 'Documento',
        key: 'document',
        value: ({ cpf, cnpj }) =>
          cpf ? applyMask(cpf, 'cpf') : cnpj ? applyMask(cnpj, 'cnpj') : null,
      },
      { title: 'Papéis', key: 'activeRoles', value: ({ activeRoles }) => activeRoles ?? 'Nenhum' },
      { title: 'Idade', key: 'age', styles: 'w-20', value: ({ age }) => age ?? '' },
    ],
    fields: [
      {
        key: 'description',
        label: 'Nome',
        errorMessage: 'Informe o nome com até 45 caracteres.',
        required: true,
        maxLength: 45,
      },
      {
        key: 'type',
        label: 'Tipo',
        type: 'select',
        errorMessage: 'Selecione o tipo.',
        required: true,
        options: [
          { value: 'F', label: 'Pessoa física' },
          { value: 'J', label: 'Pessoa jurídica' },
        ],
      },
      {
        key: 'nickname',
        label: 'Apelido / nome fantasia',
        errorMessage: 'Use até 20 caracteres.',
        maxLength: 20,
      },
      {
        key: 'cpf',
        label: 'CPF',
        mask: 'cpf',
        errorMessage: 'Informe os 11 dígitos do CPF.',
        pattern: /^(\d{11})?$/,
        placeholder: '000.000.000-00',
        visibleWhen: isPerson,
      },
      {
        key: 'rg',
        label: 'RG',
        errorMessage: 'Use até 15 caracteres.',
        maxLength: 15,
        visibleWhen: isPerson,
      },
      {
        key: 'sex',
        label: 'Sexo',
        type: 'select',
        errorMessage: '',
        options: [
          { value: 'F', label: 'Feminino' },
          { value: 'M', label: 'Masculino' },
        ],
        visibleWhen: isPerson,
      },
      {
        key: 'birthDate',
        label: 'Data de nascimento',
        type: 'date',
        errorMessage: 'Informe uma data válida.',
        visibleWhen: isPerson,
      },
      {
        key: 'cnpj',
        label: 'CNPJ',
        mask: 'cnpj',
        errorMessage: 'Informe os 14 caracteres do CNPJ.',
        pattern: /^([0-9A-Z]{12}\d{2})?$/,
        placeholder: '00.000.000/0000-00',
        hint: 'Aceita o CNPJ alfanumérico.',
        visibleWhen: isCompany,
      },
      {
        key: 'corporateName',
        label: 'Razão social',
        errorMessage: 'Use até 60 caracteres.',
        maxLength: 60,
        visibleWhen: isCompany,
      },
      {
        key: 'stateRegistration',
        label: 'Inscrição estadual',
        errorMessage: 'Use até 20 caracteres.',
        maxLength: 20,
        visibleWhen: isCompany,
      },
      {
        key: 'segmentCode',
        label: 'Segmento',
        type: 'select',
        labelKey: 'segmentDescription',
        errorMessage: '',
        hint: 'Área de atuação, no caso das startups.',
        loadOptions: (search) =>
          this.segmentoService.searchOptions(search, ({ code, description }) => ({
            value: code,
            label: description,
          })),
      },
      {
        key: 'login',
        label: 'Login',
        errorMessage: 'Use de 3 a 30 letras, números, ponto, hífen ou sublinhado.',
        pattern: /^([A-Za-z0-9._-]{3,30})?$/,
        maxLength: 30,
        hint: 'Para entrar no sistema, a entidade também precisa do papel Usuário.',
      },
      {
        key: 'password',
        label: 'Senha',
        type: 'password',
        errorMessage: 'Use de 6 a 72 caracteres.',
        pattern: /^(.{6,72})?$/,
        maxLength: 72,
        hint: 'Obrigatória no primeiro login. Na edição, deixe em branco para manter a atual.',
        visibleWhen: hasLogin,
      },
    ],
  };

  /** Os papéis aparecem na listagem, então ela é recarregada. */
  closeRoles(): void {
    this.rolesOf.set(null);
    this.page().load();
  }
}
