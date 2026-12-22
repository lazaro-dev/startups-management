import {
  Component,
  DestroyRef,
  OnDestroy,
  OnInit,
  computed,
  inject,
  input,
  output,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  ValidatorFn,
  Validators,
} from '@angular/forms';
import { Observable, of } from 'rxjs';

import { AlertComponent } from '@/app/shared/components/alert/alert.component';
import { ButtonComponent } from '@/app/shared/components/button/button.component';
import { InputComponent } from '@/app/shared/components/input/input.component';
import { ModalComponent } from '@/app/shared/components/modal/modal.component';
import { SelectComponent } from '@/app/shared/components/select/select.component';
import { SelectOption, SelectValue } from '@/app/shared/components/select/select.model';
import { CrudField, CrudFormResult, CrudImage } from '@/app/shared/crud/crud.model';

const IMAGE_TYPES = ['image/jpeg', 'image/png', 'image/webp'];
const MAX_IMAGE_SIZE = 2 * 1024 * 1024;

/** Formulário em modal montado a partir da lista de campos. */
@Component({
  selector: 'ui-crud-form',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    AlertComponent,
    ButtonComponent,
    InputComponent,
    ModalComponent,
    SelectComponent,
  ],
  templateUrl: './crud-form.component.html',
})
export class CrudFormComponent<T extends object, R> implements OnInit, OnDestroy {
  readonly title = input.required<string>();
  readonly fields = input.required<CrudField<R>[]>();
  /** Registro em edição, ou `null` para um novo. */
  readonly item = input<T | null>(null);
  readonly image = input<CrudImage<T> | null>(null);
  /** Endereço da imagem gravada, já com o parâmetro que evita o cache. */
  readonly imageUrl = input<string | null>(null);
  readonly isSaving = input(false);
  readonly errorMessage = input('');

  readonly save = output<CrudFormResult<R>>();
  readonly cancel = output<void>();

  readonly form = new FormGroup<Record<string, FormControl<SelectValue>>>({});

  /** Carregadores de opções dos campos `select`, já ligados aos valores do formulário. */
  readonly optionLoaders: Record<string, (search: string) => Observable<SelectOption[]>> = {};

  /** Campos ocultos por `visibleWhen`. */
  readonly hiddenKeys = signal<ReadonlySet<string>>(new Set());

  /** Nova imagem escolhida; `null` remove a atual; `undefined` mantém. */
  readonly pickedImage = signal<File | null | undefined>(undefined);
  readonly imageError = signal('');
  private readonly pickedImageUrl = signal<string | null>(null);
  readonly imagePreview = computed(() =>
    this.pickedImage() === undefined ? this.imageUrl() : this.pickedImageUrl(),
  );

  private readonly destroyRef = inject(DestroyRef);

  ngOnInit(): void {
    const item = this.item() as Record<string, unknown> | null;

    for (const field of this.fields()) {
      const value = item?.[field.key] ?? '';
      const control = new FormControl<SelectValue>(
        field.type === 'select' ? (value as SelectValue) : String(value),
        { nonNullable: true, validators: this.validatorsOf(field) },
      );

      this.form.addControl(field.key, control);

      // Limpar o campo avisa quem depende dele, então a limpeza segue em cadeia.
      if (field.dependsOn) {
        this.form.controls[field.dependsOn].valueChanges
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => control.setValue(''));
      }

      this.optionLoaders[field.key] = this.optionLoaderOf(field);
    }

    this.updateFieldStates();
    this.form.valueChanges
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => this.updateFieldStates());
  }

  ngOnDestroy(): void {
    this.revokePickedImageUrl();
  }

  isHidden(field: CrudField<R>): boolean {
    return this.hiddenKeys().has(field.key);
  }

  initialLabelOf(field: CrudField<R>): string {
    const item = this.item() as Record<string, unknown> | null;
    const value = item?.[field.key];

    if (field.options) {
      return field.options.find((option) => option.value === value)?.label ?? '';
    }

    return field.labelKey ? String(item?.[field.labelKey] ?? '') : '';
  }

  inputTypeOf(field: CrudField<R>): 'text' | 'date' | 'datetime-local' | 'password' {
    switch (field.type) {
      case 'date':
      case 'password':
        return field.type;
      case 'datetime':
        return 'datetime-local';
      default:
        return 'text';
    }
  }

  errorOf(field: CrudField<R>): string {
    const control = this.form.controls[field.key];

    return control.invalid && (control.touched || control.dirty) ? field.errorMessage : '';
  }

  pickImage(element: HTMLInputElement): void {
    const file = element.files?.[0];
    element.value = '';

    if (!file) {
      return;
    }

    if (!IMAGE_TYPES.includes(file.type)) {
      this.imageError.set('Escolha uma imagem JPEG, PNG ou WebP.');
      return;
    }

    if (file.size > MAX_IMAGE_SIZE) {
      this.imageError.set('A imagem deve ter no máximo 2 MB.');
      return;
    }

    this.setPickedImage(file);
  }

  removeImage(): void {
    this.setPickedImage(null);
  }

  submit(): void {
    if (this.isSaving()) {
      return;
    }

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    // getRawValue inclui os campos desabilitados, como a chave durante a edição.
    const values = this.form.getRawValue();
    const request = this.fields().map((field) => [
      field.key,
      this.isHidden(field) ? null : this.toRequestValue(field, values[field.key]),
    ]);

    this.save.emit({ request: Object.fromEntries(request) as R, image: this.pickedImage() });
  }

  /** Bloqueia ou libera cada campo conforme a edição, o campo pai e a visibilidade. */
  private updateFieldStates(): void {
    const values = this.form.getRawValue();
    const editing = this.item() !== null;
    const hidden = new Set<string>();

    for (const field of this.fields()) {
      const isHidden = !!field.visibleWhen && !field.visibleWhen(values);
      const disabled =
        isHidden ||
        (editing && !!field.readonlyOnEdit) ||
        (!!field.dependsOn && values[field.dependsOn] === '');
      const control = this.form.controls[field.key];

      if (isHidden) {
        hidden.add(field.key);
      }

      // Campo desabilitado não é validado. emitEvent: false evita chamar este método de novo.
      if (disabled && control.enabled) {
        control.disable({ emitEvent: false });
      } else if (!disabled && control.disabled) {
        control.enable({ emitEvent: false });
      }
    }

    this.hiddenKeys.set(hidden);
  }

  private optionLoaderOf(field: CrudField<R>): (search: string) => Observable<SelectOption[]> {
    const { options, loadOptions } = field;

    if (loadOptions) {
      return (search) => loadOptions(search, this.form.getRawValue());
    }

    const term = (text: string) => text.toLocaleLowerCase('pt-BR');

    return (search) =>
      of((options ?? []).filter((option) => term(option.label).includes(term(search))));
  }

  private setPickedImage(file: File | null): void {
    this.revokePickedImageUrl();
    this.imageError.set('');
    this.pickedImage.set(file);
    this.pickedImageUrl.set(file ? URL.createObjectURL(file) : null);
  }

  private revokePickedImageUrl(): void {
    const url = this.pickedImageUrl();

    if (url) {
      URL.revokeObjectURL(url);
    }
  }

  private toRequestValue(field: CrudField<R>, rawValue: SelectValue): SelectValue | null {
    if (field.type === 'select') {
      return rawValue === '' ? null : rawValue;
    }

    const value = String(rawValue).trim();

    if (field.type === 'number' || field.type === 'date' || field.type === 'datetime') {
      if (value === '') {
        return null;
      }

      return field.type === 'number' ? Number(value) : value;
    }

    return value;
  }

  private validatorsOf(field: CrudField<R>): ValidatorFn[] {
    const validators: ValidatorFn[] = [];

    if (field.required) {
      validators.push(Validators.required);

      if (field.type !== 'select') {
        // Ao menos um caractere que não seja espaço.
        validators.push(Validators.pattern(/\S/));
      }
    }

    if (field.maxLength) {
      validators.push(Validators.maxLength(field.maxLength));
    }

    if (field.pattern) {
      validators.push(Validators.pattern(field.pattern));
    }

    return validators;
  }
}
