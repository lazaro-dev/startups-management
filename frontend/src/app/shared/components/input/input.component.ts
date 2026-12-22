import { Component, computed, forwardRef, input, signal } from '@angular/core';
import { ControlValueAccessor, NG_VALUE_ACCESSOR } from '@angular/forms';

import { MaskName, applyMask, unmask } from '@/app/shared/masks/mask';

@Component({
  selector: 'ui-input',
  standalone: true,
  templateUrl: './input.component.html',
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => InputComponent),
      multi: true,
    },
  ],
})
export class InputComponent implements ControlValueAccessor {
  readonly id = input.required<string>();
  readonly label = input('');
  readonly placeholder = input('');
  readonly type = input<
    'text' | 'email' | 'password' | 'search' | 'number' | 'date' | 'datetime-local'
  >('text');
  readonly maxlength = input<number | null>(null);
  readonly required = input(false);
  readonly hint = input('');
  readonly errorMessage = input('');
  readonly uppercase = input(false);
  readonly lettersOnly = input(false);
  readonly digitsOnly = input(false);
  /** Quantidade de linhas; quando informada, o campo vira um `textarea`. */
  readonly rows = input<number | null>(null);
  /** Formata o texto exibido; o valor do formulário continua sem formatação. */
  readonly mask = input<MaskName | null>(null);

  readonly value = signal('');
  readonly displayValue = computed(() => {
    const mask = this.mask();

    return mask ? applyMask(this.value(), mask) : this.value();
  });
  readonly disabled = signal(false);

  private onChange: (value: string) => void = () => {};
  private onTouched: () => void = () => {};

  writeValue(value: string | null): void {
    this.value.set(value ?? '');
  }

  registerOnChange(fn: (value: string) => void): void {
    this.onChange = fn;
  }

  registerOnTouched(fn: () => void): void {
    this.onTouched = fn;
  }

  setDisabledState(isDisabled: boolean): void {
    this.disabled.set(isDisabled);
  }

  handleInput(element: HTMLInputElement | HTMLTextAreaElement): void {
    const mask = this.mask();
    let value = mask ? unmask(element.value, mask) : element.value;

    if (this.lettersOnly()) {
      value = value.replace(/[^a-zA-Z]/g, '');
    }

    if (this.digitsOnly()) {
      value = value.replace(/[^0-9]/g, '');
    }

    if (this.uppercase()) {
      value = value.toUpperCase();
    }

    this.value.set(value);
    this.onChange(value);

    // Se o caractere digitado foi descartado, o signal não muda e o Angular não atualiza o campo.
    const display = this.displayValue();

    if (element.value !== display) {
      element.value = display;
    }
  }

  handleBlur(): void {
    this.onTouched();
  }
}
