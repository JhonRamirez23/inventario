import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';
import { apiDetail, apiFieldErrors } from '../../core/api/api-error';

@Component({
  standalone: true,
  imports: [ReactiveFormsModule],
  template: `
    <main class="login-page">
      <section class="login-art">
        <div class="login-art-inner">
          <div class="brand brand-light"><span class="brand-mark">I</span><span>Inventario<br><small>Gestión operativa</small></span></div>
          <div class="login-message"><span class="eyebrow">CONTROL · ORDEN · CRECIMIENTO</span><h1>Todo en su lugar.<br><em>Todo bajo control.</em></h1><p>Una vista clara para cuidar el inventario, registrar compras y gestionar tu equipo.</p></div>
          <div class="art-note"><span class="art-note-icon">✦</span><span>Operación simple,<br>información confiable.</span></div>
        </div>
        <div class="art-orbit orbit-one"></div><div class="art-orbit orbit-two"></div><div class="art-glow"></div>
      </section>
      <section class="login-panel">
        <div class="login-form-wrap">
          <span class="eyebrow accent">BIENVENIDO</span>
          <h2>Inicia sesión</h2>
          <p class="muted">Ingresa tus credenciales para continuar.</p>
          <form [formGroup]="form" (ngSubmit)="submit()" novalidate>
            <label for="username">Usuario</label>
            <input id="username" type="text" formControlName="username" autocomplete="username" placeholder="Tu usuario" />
            @if (form.controls.username.touched && form.controls.username.invalid) { <small class="field-error">Ingresa tu usuario.</small> }
            @if (fieldErrors()['username']) { <small class="field-error">{{ fieldErrors()['username'] }}</small> }
            <label for="password">Contraseña</label>
            <input id="password" type="password" formControlName="password" autocomplete="current-password" placeholder="Tu contraseña" />
            @if (form.controls.password.touched && form.controls.password.invalid) { <small class="field-error">Ingresa tu contraseña.</small> }
            @if (fieldErrors()['password']) { <small class="field-error">{{ fieldErrors()['password'] }}</small> }
            @if (message()) { <div class="notice notice-error" role="alert">{{ message() }}</div> }
            <button class="button button-primary button-wide" type="submit" [disabled]="form.invalid || busy()">{{ busy() ? 'Ingresando…' : 'Ingresar' }} <span aria-hidden="true">→</span></button>
          </form>
          <div class="login-foot">Acceso protegido · Inventario y nómina</div>
        </div>
      </section>
    </main>
  `,
})
export class LoginPage {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  protected readonly form = this.fb.nonNullable.group({ username: ['', Validators.required], password: ['', Validators.required] });
  protected readonly message = signal('');
  protected readonly fieldErrors = signal<Record<string, string>>({});
  protected readonly busy = signal(false);

  submit(): void {
    if (this.form.invalid || this.busy()) return;
    this.busy.set(true); this.message.set(''); this.fieldErrors.set({});
    const { username, password } = this.form.getRawValue();
    this.auth.login(username, password).subscribe({
      next: () => {
        this.busy.set(false);
        const roles = this.auth.session()?.roles ?? [];
        void this.router.navigate([roles.includes('NOMINA') && !roles.includes('COMPRAS') && !roles.includes('SUPERADMIN') ? '/nomina' : '/productos']);
      },
      error: (error: unknown) => {
        this.busy.set(false); this.message.set(apiDetail(error, 'No fue posible iniciar sesión. Revisa tus credenciales.'));
        this.fieldErrors.set(apiFieldErrors(error));
      },
    });
  }
}
