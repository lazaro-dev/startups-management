import { Component, inject, output, signal } from '@angular/core';
import {
  AbstractControl,
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { finalize } from 'rxjs';

import { AuthStateService } from '@/app/core/auth/services/auth-state.service';
import { AlertComponent } from '@/app/shared/components/alert/alert.component';
import { ButtonComponent } from '@/app/shared/components/button/button.component';
import { InputComponent } from '@/app/shared/components/input/input.component';
import { ModalComponent } from '@/app/shared/components/modal/modal.component';
import { getApiErrorMessage } from '@/app/shared/crud/api-error';

const sameAsNewPassword = (group: AbstractControl): ValidationErrors | null =>
  group.get('newPassword')?.value === group.get('confirmation')?.value ? null : { mismatch: true };

/** Troca da senha do próprio usuário logado. */
@Component({
  selector: 'app-change-password',
  standalone: true,
  imports: [ReactiveFormsModule, AlertComponent, ButtonComponent, InputComponent, ModalComponent],
  template: `
    <ui-modal title="Alterar senha" (close)="close.emit()">
      @if (done()) {
        <div class="space-y-4 px-6 py-5">
          <ui-alert variant="success" message="Senha alterada com sucesso." />
          <div class="flex justify-end">
            <ui-button (clicked)="close.emit()">Fechar</ui-button>
          </div>
        </div>
      } @else {
        <form [formGroup]="form" (submit)="save(); $event.preventDefault()">
          <div class="space-y-4 px-6 py-5">
            @if (errorMessage()) {
              <ui-alert variant="error" [message]="errorMessage()" />
            }

            <ui-input
              [id]="'change-password-current'"
              label="Senha atual"
              type="password"
              formControlName="currentPassword"
              [required]="true"
            />
            <ui-input
              [id]="'change-password-new'"
              label="Nova senha"
              type="password"
              formControlName="newPassword"
              hint="De 6 a 72 caracteres."
              [required]="true"
            />
            <ui-input
              [id]="'change-password-confirmation'"
              label="Confirme a nova senha"
              type="password"
              formControlName="confirmation"
              [required]="true"
            />
          </div>

          <div class="flex justify-end gap-3 border-t border-slate-100 px-6 py-5">
            <ui-button variant="secondary" [disabled]="isSaving()" (clicked)="close.emit()">
              Cancelar
            </ui-button>
            <ui-button type="submit" [loading]="isSaving()">Salvar</ui-button>
          </div>
        </form>
      }
    </ui-modal>
  `,
})
export class ChangePasswordComponent {
  private readonly auth = inject(AuthStateService);

  readonly close = output<void>();

  readonly form = new FormGroup(
    {
      currentPassword: new FormControl('', { nonNullable: true, validators: Validators.required }),
      newPassword: new FormControl('', {
        nonNullable: true,
        validators: [Validators.required, Validators.minLength(6), Validators.maxLength(72)],
      }),
      confirmation: new FormControl('', { nonNullable: true, validators: Validators.required }),
    },
    { validators: sameAsNewPassword },
  );

  readonly isSaving = signal(false);
  readonly done = signal(false);
  readonly errorMessage = signal('');

  save(): void {
    const errorMessage = this.validationMessage();

    if (errorMessage) {
      this.errorMessage.set(errorMessage);
      return;
    }

    const { currentPassword, newPassword } = this.form.getRawValue();
    this.isSaving.set(true);
    this.errorMessage.set('');

    this.auth
      .changePassword(currentPassword, newPassword)
      .pipe(finalize(() => this.isSaving.set(false)))
      .subscribe({
        next: () => this.done.set(true),
        error: (error) =>
          this.errorMessage.set(getApiErrorMessage(error, 'Não foi possível alterar a senha.')),
      });
  }

  private validationMessage(): string {
    const { currentPassword, newPassword } = this.form.controls;

    if (currentPassword.invalid || newPassword.hasError('required')) {
      return 'Preencha a senha atual e a nova senha.';
    }

    if (newPassword.invalid) {
      return 'A nova senha deve ter de 6 a 72 caracteres.';
    }

    return this.form.hasError('mismatch') ? 'A confirmação não confere com a nova senha.' : '';
  }
}
