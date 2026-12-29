import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { apiDetail, apiFieldErrors } from '../../../core/api/api-error';
import { UsersService } from '../data-access/users.service';

@Component({
  standalone: true,
  imports: [ReactiveFormsModule],
  template: `
    <section class="page-heading">
      <div><span class="eyebrow accent">ADMINISTRACIÓN</span><h1>Usuarios</h1><p class="muted">Crea accesos para compras y nómina.</p></div>
    </section>
    <section class="panel">
      <form class="form-grid" [formGroup]="form" (ngSubmit)="submit()" novalidate>
        <div class="field">
          <label for="new-username">Nombre de usuario</label>
          <input id="new-username" type="text" formControlName="username" autocomplete="off" maxlength="120" />
          @if (form.controls.username.touched && form.controls.username.invalid) { <small class="field-error">Ingresa un nombre de usuario.</small> }
          @if (fieldErrors()['username']) { <small class="field-error">{{ fieldErrors()['username'] }}</small> }
        </div>
        <div class="field">
          <label for="new-password">Contraseña inicial</label>
          <input id="new-password" type="password" formControlName="password" autocomplete="new-password" />
          @if (form.controls.password.touched && form.controls.password.invalid) { <small class="field-error">Usa entre 8 y 72 caracteres.</small> }
          @if (fieldErrors()['password']) { <small class="field-error">{{ fieldErrors()['password'] }}</small> }
        </div>
        <div class="field">
          <label for="new-role">Rol</label>
          <select id="new-role" formControlName="role">
            <option value="COMPRAS">Compras</option>
            <option value="NOMINA">Nómina</option>
          </select>
        </div>
        @if (message()) { <div class="notice" [class.notice-error]="isError()" [attr.role]="isError() ? 'alert' : 'status'">{{ message() }}</div> }
        <div class="form-actions"><button class="button button-primary" type="submit" [disabled]="form.invalid || busy()">{{ busy() ? 'Creando…' : 'Crear usuario' }}</button></div>
      </form>
    </section>
  `,
})
export class UsersPage {
  private readonly fb = inject(FormBuilder);
  private readonly users = inject(UsersService);
  protected readonly form = this.fb.nonNullable.group({
    username: ['', [Validators.required, Validators.maxLength(120)]],
    password: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
    role: ['COMPRAS' as 'COMPRAS' | 'NOMINA', Validators.required],
  });
  protected readonly message = signal('');
  protected readonly isError = signal(false);
  protected readonly fieldErrors = signal<Record<string, string>>({});
  protected readonly busy = signal(false);

  submit(): void {
    if (this.form.invalid || this.busy()) return;
    this.busy.set(true);
    this.message.set('');
    this.isError.set(false);
    this.fieldErrors.set({});
    this.users.create(this.form.getRawValue()).subscribe({
      next: (user) => {
        this.busy.set(false);
        this.form.reset({ username: '', password: '', role: 'COMPRAS' });
        this.isError.set(false);
        this.message.set(`Usuario ${user.username} creado con rol ${user.role}.`);
      },
      error: (error: unknown) => {
        this.busy.set(false);
        this.isError.set(true);
        this.message.set(error instanceof HttpErrorResponse && error.status === 409
          ? 'Ese nombre de usuario ya existe. Elige otro para continuar.'
          : apiDetail(error, 'No fue posible crear el usuario.'));
        this.fieldErrors.set(apiFieldErrors(error));
      },
    });
  }
}
