import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { finalize } from 'rxjs';

import { AuthStateService } from '@/app/core/auth/services/auth-state.service';
import { AlertComponent } from '@/app/shared/components/alert/alert.component';
import { ButtonComponent } from '@/app/shared/components/button/button.component';
import { InputComponent } from '@/app/shared/components/input/input.component';
import { getApiErrorMessage } from '@/app/shared/crud/api-error';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ReactiveFormsModule, AlertComponent, ButtonComponent, InputComponent],
  templateUrl: './login.component.html',
})
export class LoginComponent {
  private readonly auth = inject(AuthStateService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  readonly form = new FormGroup({
    login: new FormControl('', { nonNullable: true, validators: Validators.required }),
    password: new FormControl('', { nonNullable: true, validators: Validators.required }),
  });

  readonly isLoading = signal(false);
  readonly errorMessage = signal(
    this.route.snapshot.queryParamMap.has('expired')
      ? 'Sua sessão expirou. Entre novamente para continuar.'
      : '',
  );

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.errorMessage.set('Informe o login e a senha.');
      return;
    }

    const { login, password } = this.form.getRawValue();
    this.isLoading.set(true);
    this.errorMessage.set('');

    this.auth
      .login(login, password)
      .pipe(finalize(() => this.isLoading.set(false)))
      .subscribe({
        next: () => this.router.navigateByUrl(this.returnUrl()),
        error: (error) =>
          this.errorMessage.set(
            getApiErrorMessage(error, 'Não foi possível entrar. Tente novamente.'),
          ),
      });
  }

  /** Só aceita caminhos internos, para o parâmetro não levar a outro site. */
  private returnUrl(): string {
    const url = this.route.snapshot.queryParamMap.get('returnUrl');

    return url?.startsWith('/') && !url.startsWith('//') && !url.startsWith('/login') ? url : '/';
  }
}
