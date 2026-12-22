import { Component, OnInit, computed, inject, input, output, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { Observable, finalize } from 'rxjs';

import { RelacaoService } from '@/app/features/relacoes/services/relacao.service';
import { AlertComponent } from '@/app/shared/components/alert/alert.component';
import { ButtonComponent } from '@/app/shared/components/button/button.component';
import { TableCellTemplateDirective } from '@/app/shared/components/data-table/table-cell-template.directive';
import { TableColumn } from '@/app/shared/components/data-table/table-column.model';
import { TableComponent } from '@/app/shared/components/data-table/table.component';
import { ModalComponent } from '@/app/shared/components/modal/modal.component';
import { SelectComponent } from '@/app/shared/components/select/select.component';
import { SelectOption, SelectValue } from '@/app/shared/components/select/select.model';
import { getApiErrorMessage } from '@/app/shared/crud/api-error';
import { formatDate } from '@/app/shared/format/date';
import { PAPEL } from '@/app/core/auth/models/papel';
import { Entidade, EntidadeRelacao } from '../../models/entidade.model';
import { EntidadeService } from '../../services/entidade.service';

/** Papéis da entidade: atribuir, cancelar (sem apagar o histórico) e reativar. */
@Component({
  selector: 'app-entidade-papeis',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    AlertComponent,
    ButtonComponent,
    ModalComponent,
    SelectComponent,
    TableComponent,
    TableCellTemplateDirective,
  ],
  templateUrl: './entidade-papeis.component.html',
})
export class EntidadePapeisComponent implements OnInit {
  readonly entidade = input.required<Entidade>();
  readonly close = output<void>();

  private readonly service = inject(EntidadeService);
  private readonly relacaoService = inject(RelacaoService);

  readonly roles = signal<EntidadeRelacao[]>([]);
  readonly isLoading = signal(false);
  readonly isSaving = signal(false);
  readonly errorMessage = signal('');
  readonly successMessage = signal('');

  readonly relationControl = new FormControl<SelectValue>('', { nonNullable: true });
  readonly responsibleControl = new FormControl<SelectValue>('', { nonNullable: true });

  private readonly relationCode = toSignal(this.relationControl.valueChanges, {
    initialValue: '' as SelectValue,
  });
  /** O responsável só existe no papel Startup. */
  readonly isStartup = computed(() => this.relationCode() === PAPEL.STARTUP);

  readonly columns: TableColumn<EntidadeRelacao>[] = [
    { title: 'Papel', key: 'relationDescription' },
    { title: 'Início', key: 'startDate', value: ({ startDate }) => formatDate(startDate) },
    {
      title: 'Situação',
      key: 'situation',
      value: ({ active, cancelDate }) =>
        active ? 'Ativo' : `Cancelado em ${formatDate(cancelDate)}`,
    },
    {
      title: 'Responsável',
      key: 'responsibleName',
      value: ({ responsibleName }) => responsibleName ?? '',
    },
    { title: '', key: 'actions', align: 'end', styles: 'w-28' },
  ];

  readonly loadRelations = (search: string): Observable<SelectOption[]> =>
    this.relacaoService.searchOptions(search, ({ code, description }) => ({
      value: code,
      label: description,
    }));

  readonly loadResponsibles = (search: string): Observable<SelectOption[]> =>
    this.service.searchOptions(
      search,
      ({ code, description }) => ({ value: code, label: description }),
      { relation: PAPEL.RESPONSAVEL },
    );

  ngOnInit(): void {
    this.load();
  }

  add(): void {
    const relationCode = this.relationControl.value;

    if (relationCode === '') {
      this.errorMessage.set('Selecione o papel.');
      return;
    }

    const responsible = this.isStartup() ? this.responsibleControl.value : '';

    this.run(
      this.service.addRole(this.entidade().code, {
        relationCode: Number(relationCode),
        responsibleCode: responsible === '' ? null : Number(responsible),
      }),
      'Papel atribuído.',
      () => {
        this.relationControl.setValue('');
        this.responsibleControl.setValue('');
      },
    );
  }

  reactivate(role: EntidadeRelacao): void {
    this.run(
      this.service.addRole(this.entidade().code, {
        relationCode: role.relationCode,
        responsibleCode: role.responsibleCode,
      }),
      'Papel reativado.',
    );
  }

  cancelRole(role: EntidadeRelacao): void {
    if (!window.confirm(`Deseja cancelar o papel ${role.relationDescription}?`)) {
      return;
    }

    this.run(this.service.cancelRole(this.entidade().code, role.relationCode), 'Papel cancelado.');
  }

  private run(request: Observable<unknown>, success: string, onSuccess?: () => void): void {
    this.isSaving.set(true);
    this.errorMessage.set('');
    this.successMessage.set('');

    request.pipe(finalize(() => this.isSaving.set(false))).subscribe({
      next: () => {
        this.successMessage.set(success);
        onSuccess?.();
        this.load();
      },
      error: (error) =>
        this.errorMessage.set(
          getApiErrorMessage(error, 'Não foi possível concluir. Tente novamente.'),
        ),
    });
  }

  private load(): void {
    this.isLoading.set(true);

    this.service
      .findRoles(this.entidade().code)
      .pipe(finalize(() => this.isLoading.set(false)))
      .subscribe({
        next: (roles) => this.roles.set(roles),
        error: (error) =>
          this.errorMessage.set(getApiErrorMessage(error, 'Não foi possível carregar os papéis.')),
      });
  }
}
