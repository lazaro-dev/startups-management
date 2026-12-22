import { Component, computed, forwardRef, input, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ControlValueAccessor, NG_VALUE_ACCESSOR } from '@angular/forms';
import { Observable, Subject, catchError, debounce, of, switchMap, timer } from 'rxjs';

import { SelectOption, SelectValue } from './select.model';

const SEARCH_DEBOUNCE_MS = 300;

/** Seleção com pesquisa: as opções vêm da API conforme o usuário digita. */
@Component({
  selector: 'ui-select',
  standalone: true,
  templateUrl: './select.component.html',
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => SelectComponent),
      multi: true,
    },
  ],
})
export class SelectComponent implements ControlValueAccessor {
  readonly id = input.required<string>();
  readonly label = input('');
  readonly placeholder = input('Selecione ou digite para pesquisar');
  readonly required = input(false);
  readonly hint = input('');
  readonly errorMessage = input('');
  /** Texto do valor inicial, já que as opções só são carregadas ao abrir a lista. */
  readonly initialLabel = input('');
  readonly loadOptions = input.required<(search: string) => Observable<SelectOption[]>>();

  readonly value = signal<SelectValue>('');
  readonly disabled = signal(false);
  readonly isOpen = signal(false);
  readonly isLoading = signal(false);
  readonly hasError = signal(false);
  readonly options = signal<SelectOption[]>([]);
  readonly activeIndex = signal(-1);

  /** Texto em digitação; `null` quando o campo mostra a opção selecionada. */
  private readonly typedText = signal<string | null>(null);
  private readonly selectedLabel = signal<string | null>(null);

  private readonly valueLabel = computed(() =>
    this.value() === '' ? '' : (this.selectedLabel() ?? (this.initialLabel() || `${this.value()}`)),
  );
  readonly displayValue = computed(() => this.typedText() ?? this.valueLabel());

  private readonly searches = new Subject<{ search: string; delay: number }>();

  private onChange: (value: SelectValue) => void = () => {};
  private onTouched: () => void = () => {};

  constructor() {
    this.searches
      .pipe(
        debounce(({ delay }) => timer(delay)),
        // switchMap descarta a resposta de uma pesquisa antiga que chegue depois da mais recente.
        switchMap(({ search }) => this.loadOptions()(search).pipe(catchError(() => of(null)))),
        takeUntilDestroyed(),
      )
      .subscribe((options) => {
        this.options.set(options ?? []);
        this.hasError.set(options === null);
        this.activeIndex.set(options?.length ? 0 : -1);
        this.isLoading.set(false);
      });
  }

  writeValue(value: SelectValue | null): void {
    this.value.set(value ?? '');
    this.selectedLabel.set(null);
    this.typedText.set(null);
  }

  registerOnChange(fn: (value: SelectValue) => void): void {
    this.onChange = fn;
  }

  registerOnTouched(fn: () => void): void {
    this.onTouched = fn;
  }

  setDisabledState(isDisabled: boolean): void {
    this.disabled.set(isDisabled);
  }

  open(): void {
    if (!this.isOpen() && !this.disabled()) {
      this.isOpen.set(true);
      this.search('', 0);
    }
  }

  handleInput(text: string): void {
    this.isOpen.set(true);
    this.typedText.set(text);
    this.search(text.trim(), SEARCH_DEBOUNCE_MS);
  }

  handleKeydown(event: KeyboardEvent): void {
    if (event.key === 'ArrowDown' || event.key === 'ArrowUp') {
      event.preventDefault();

      if (this.isOpen()) {
        this.moveActive(event.key === 'ArrowDown' ? 1 : -1);
      } else {
        this.open();
      }
      return;
    }

    if (!this.isOpen()) {
      return;
    }

    if (event.key === 'Enter') {
      // Com a lista aberta, Enter escolhe a opção em vez de enviar o formulário.
      event.preventDefault();
      const option = this.options()[this.activeIndex()];

      if (option && !this.isLoading()) {
        this.select(option);
      }
    } else if (event.key === 'Escape') {
      // Fecha só a lista, e não o modal.
      event.stopPropagation();
      this.close();
    }
  }

  handleBlur(): void {
    // Apagar todo o texto limpa a seleção; um texto sem escolha volta à opção anterior.
    if (this.typedText()?.trim() === '' && this.value() !== '') {
      this.selectedLabel.set(null);
      this.setValue('');
    }

    this.close();
    this.onTouched();
  }

  select(option: SelectOption): void {
    this.selectedLabel.set(option.label);

    if (option.value !== this.value()) {
      this.setValue(option.value);
    }

    this.close();
  }

  private search(search: string, delay: number): void {
    this.isLoading.set(true);
    this.searches.next({ search, delay });
  }

  private setValue(value: SelectValue): void {
    this.value.set(value);
    this.onChange(value);
  }

  private close(): void {
    this.isOpen.set(false);
    this.typedText.set(null);
  }

  private moveActive(step: number): void {
    const count = this.options().length;

    if (count > 0) {
      this.activeIndex.update((index) => (index + step + count) % count);
    }
  }
}
