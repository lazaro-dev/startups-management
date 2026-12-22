import { Component, DestroyRef, OnInit, computed, inject, input, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  EMPTY,
  Observable,
  Subject,
  catchError,
  debounceTime,
  finalize,
  map,
  of,
  switchMap,
} from 'rxjs';

import { AlertComponent } from '@/app/shared/components/alert/alert.component';
import { ButtonComponent } from '@/app/shared/components/button/button.component';
import { CrudFormComponent } from '@/app/shared/components/crud-form/crud-form.component';
import { TableCellTemplateDirective } from '@/app/shared/components/data-table/table-cell-template.directive';
import {
  PaginatedData,
  TableColumn,
  TablePageChange,
} from '@/app/shared/components/data-table/table-column.model';
import { TableComponent } from '@/app/shared/components/data-table/table.component';
import { getApiErrorMessage } from '@/app/shared/crud/api-error';
import { CrudConfig, CrudFormResult, CrudId } from '@/app/shared/crud/crud.model';
import { CrudService } from '@/app/shared/crud/crud.service';

const PAGE_SIZE = 10;
const SEARCH_DEBOUNCE_MS = 300;

/** Tela completa de cadastro (pesquisa, listagem paginada e formulário) guiada por configuração. */
@Component({
  selector: 'ui-crud-page',
  standalone: true,
  imports: [
    AlertComponent,
    ButtonComponent,
    CrudFormComponent,
    TableComponent,
    TableCellTemplateDirective,
  ],
  templateUrl: './crud-page.component.html',
})
export class CrudPageComponent<T extends object, R> implements OnInit {
  readonly config = input.required<CrudConfig<T, R>>();
  readonly service = input.required<CrudService<T, R>>();
  /** Só consulta: esconde Novo, Editar e Excluir (ex.: papel sem permissão de alterar). */
  readonly readOnly = input(false);

  readonly data = signal<PaginatedData<T>>({
    content: [],
    page: 1,
    size: PAGE_SIZE,
    totalItems: 0,
    totalPages: 0,
  });
  readonly searchTerm = signal('');
  readonly editingItem = signal<T | null>(null);

  readonly isLoading = signal(false);
  readonly isSaving = signal(false);
  readonly isModalOpen = signal(false);

  readonly successMessage = signal('');
  readonly errorMessage = signal('');
  readonly formErrorMessage = signal('');

  /** Muda a cada carga, para que as imagens sejam conferidas de novo após uma alteração. */
  readonly imageVersion = signal(Date.now());

  readonly columns = computed<TableColumn<T>[]>(() => {
    const { image, columns, rowActions } = this.config();
    const readOnly = this.readOnly();
    const actions: TableColumn<T>[] =
      readOnly && !rowActions?.length
        ? []
        : [
            {
              title: 'Ações',
              key: 'actions',
              align: 'end',
              styles: readOnly ? 'w-32' : rowActions?.length ? 'w-72' : 'w-56',
            },
          ];

    return [
      ...(image ? [{ title: '', key: 'image', styles: 'w-16' }] : []),
      ...columns,
      ...actions,
    ];
  });

  private readonly destroyRef = inject(DestroyRef);
  private readonly pageRequests = new Subject<number>();
  private readonly searchChanges = new Subject<void>();

  constructor() {
    // switchMap descarta a resposta de uma pesquisa antiga que chegue depois da mais recente.
    this.pageRequests
      .pipe(
        switchMap((page) => this.fetch(page)),
        takeUntilDestroyed(),
      )
      .subscribe((data) => this.showPage(data));

    this.searchChanges
      .pipe(debounceTime(SEARCH_DEBOUNCE_MS), takeUntilDestroyed())
      .subscribe(() => this.load(1));
  }

  ngOnInit(): void {
    this.load(1);
  }

  load(page = this.data().page): void {
    this.imageVersion.set(Date.now());
    this.pageRequests.next(page);
  }

  imageUrlOf(item: T | null): string | null {
    const url = item ? this.config().image?.url(item) : null;

    return url ? `${url}?v=${this.imageVersion()}` : null;
  }

  onSearch(value: string): void {
    this.searchTerm.set(value);
    this.searchChanges.next();
  }

  onPageChange({ page }: TablePageChange): void {
    this.load(page);
  }

  openForm(item: T | null): void {
    this.editingItem.set(item);
    this.clearMessages();
    this.isModalOpen.set(true);
  }

  closeForm(): void {
    if (!this.isSaving()) {
      this.isModalOpen.set(false);
    }
  }

  save({ request, image }: CrudFormResult<R>): void {
    const item = this.editingItem();
    const config = this.config();
    const operation = item
      ? this.service().update(config.getId(item), request)
      : this.service().create(request);

    this.isSaving.set(true);
    this.formErrorMessage.set('');

    operation
      .pipe(
        // A imagem só pode ser enviada depois que o registro existe. Se ela falhar, o registro
        // já foi salvo: o modal fecha e o erro aparece na página, para não criar o registro de novo.
        switchMap((saved) =>
          config.image && image !== undefined
            ? this.saveImage(config.getId(saved), config.image.path, image)
            : of(null),
        ),
        finalize(() => this.isSaving.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (imageError) => {
          this.isModalOpen.set(false);
          // Antes das mensagens: a recarga limpa o erro da carga anterior.
          this.load();

          if (imageError === null) {
            this.successMessage.set('Registro salvo com sucesso!');
          } else {
            this.errorMessage.set(`O registro foi salvo, mas a imagem não: ${imageError}`);
          }
        },
        error: (error) =>
          this.formErrorMessage.set(
            getApiErrorMessage(error, 'Não foi possível salvar o registro. Tente novamente.'),
          ),
      });
  }

  remove(item: T): void {
    const id = this.config().getId(item);

    if (!window.confirm(`Deseja realmente excluir (${id})?`)) {
      return;
    }

    this.clearMessages();

    this.service()
      .delete(id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.successMessage.set('Registro excluído com sucesso!');
          this.load();
        },
        error: (error) =>
          this.errorMessage.set(
            getApiErrorMessage(error, 'Não foi possível excluir o registro. Tente novamente.'),
          ),
      });
  }

  /** Emite `null` se der certo ou a mensagem de erro. */
  private saveImage(id: CrudId, path: string, file: File | null): Observable<string | null> {
    const request = file
      ? this.service().saveImage(id, path, file)
      : this.service().deleteImage(id, path);

    return request.pipe(
      map(() => null),
      catchError((error) => of(getApiErrorMessage(error, 'tente enviá-la novamente.'))),
    );
  }

  private fetch(page: number): Observable<PaginatedData<T>> {
    this.isLoading.set(true);
    this.errorMessage.set('');

    return this.service()
      .search({ search: this.searchTerm().trim(), page, size: PAGE_SIZE })
      .pipe(
        // Tratado aqui dentro para que um erro não encerre o fluxo das próximas consultas.
        catchError((error) => {
          this.isLoading.set(false);
          this.errorMessage.set(
            getApiErrorMessage(
              error,
              'Não foi possível carregar os registros. Verifique a conexão com a API.',
            ),
          );
          return EMPTY;
        }),
      );
  }

  private showPage(data: PaginatedData<T>): void {
    // A página deixou de existir, por exemplo, ao excluir o último item dela.
    if (data.totalPages > 0 && data.page > data.totalPages) {
      this.load(data.totalPages);
      return;
    }

    this.data.set(data);
    this.isLoading.set(false);
  }

  private clearMessages(): void {
    this.successMessage.set('');
    this.errorMessage.set('');
    this.formErrorMessage.set('');
  }
}
