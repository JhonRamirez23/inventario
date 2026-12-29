import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { apiDetail, apiFieldErrors } from '../../core/api/api-error';

interface Employee { id: string; documentNumber: string; firstName: string; lastName: string; baseSalary: number; active: boolean }
interface PayrollRun { id: string; periodStart: string; periodEnd: string; status: string; total: number; items: { employeeId: string; employeeName: string; grossAmount: number; deductions: number; netAmount: number }[] }

@Component({
  standalone: true,
  imports: [CurrencyPipe, DatePipe, ReactiveFormsModule],
  template: `
    <div class="page-heading"><div><span class="eyebrow accent">EQUIPO Y PAGOS</span><h1>Empleados y nómina</h1><p>Administra el equipo y liquida periodos de forma sencilla.</p></div><div class="heading-stat"><span class="stat-icon stat-purple">♙</span><div><strong>{{ employees().length }}</strong><small>empleados activos</small></div></div></div>
    <div class="payroll-grid">
      <section class="panel"><div class="section-head"><div><h2>Equipo</h2><p class="muted">Empleados registrados y activos.</p></div><button class="button button-primary button-small" type="button" (click)="showEmployeeForm.update((value) => !value)">{{ showEmployeeForm() ? 'Cerrar' : '＋ Agregar empleado' }}</button></div>
        @if (showEmployeeForm()) { <form class="employee-form" [formGroup]="employeeForm" (ngSubmit)="createEmployee()">
          <label>Documento<input formControlName="documentNumber" />@if (employeeErrors()['documentNumber']) { <small class="field-error">{{ employeeErrors()['documentNumber'] }}</small> }</label>
          <label>Nombres<input formControlName="firstName" />@if (employeeErrors()['firstName']) { <small class="field-error">{{ employeeErrors()['firstName'] }}</small> }</label>
          <label>Apellidos<input formControlName="lastName" />@if (employeeErrors()['lastName']) { <small class="field-error">{{ employeeErrors()['lastName'] }}</small> }</label>
          <label>Salario base<input type="number" min="0" step="0.01" formControlName="baseSalary" />@if (employeeErrors()['baseSalary']) { <small class="field-error">{{ employeeErrors()['baseSalary'] }}</small> }</label>
          <div class="full-width form-actions"><button class="button button-primary button-small" [disabled]="employeeForm.invalid || employeeBusy()">{{ employeeBusy() ? 'Guardando…' : 'Guardar empleado' }}</button></div>
        </form> }
        @if (employeeMessage()) { <div class="notice" [class.notice-error]="employeeError()" role="status">{{ employeeMessage() }}</div> }
        <div class="table-wrap"><table><thead><tr><th>EMPLEADO</th><th>DOCUMENTO</th><th>SALARIO BASE</th><th>ESTADO</th></tr></thead><tbody>
          @for (employee of employees(); track employee.id) { <tr><td><div class="product-cell"><span class="employee-avatar">{{ employee.firstName.slice(0, 1) }}{{ employee.lastName.slice(0, 1) }}</span><div><strong>{{ employee.firstName }} {{ employee.lastName }}</strong><small>Empleado</small></div></div></td><td>{{ employee.documentNumber }}</td><td class="money">{{ employee.baseSalary | currency:'COP':'symbol-narrow':'1.0-0' }}</td><td><span class="active-pill">Activo</span></td></tr> }
        </tbody></table></div>
        @if (!employees().length && !loading()) { <div class="empty-state">Aún no hay empleados activos.</div> }
      </section>
      <section class="panel liquidation-panel"><div class="section-head"><div><span class="eyebrow accent">PROCESO DE PAGO</span><h2>Liquidar periodo</h2></div><span class="step-badge">NÓMINA</span></div><p class="muted">El cálculo usa el salario base completo y deducciones de cero, según el alcance del MVP.</p>
        <form [formGroup]="payrollForm" (ngSubmit)="liquidate()" class="liquidation-form">
          <label>Inicio del periodo<input type="date" formControlName="periodStart" />@if (payrollErrors()['periodStart']) { <small class="field-error">{{ payrollErrors()['periodStart'] }}</small> }</label>
          <label>Fin del periodo<input type="date" formControlName="periodEnd" />@if (payrollErrors()['periodEnd']) { <small class="field-error">{{ payrollErrors()['periodEnd'] }}</small> }</label>
          @if (payrollMessage()) { <div class="notice" [class.notice-error]="payrollError()" role="status">{{ payrollMessage() }}</div> }
          <button class="button button-primary button-wide" [disabled]="payrollForm.invalid || payrollBusy() || employees().length === 0">{{ payrollBusy() ? 'Liquidando…' : 'Calcular y guardar liquidación' }} <span>→</span></button>
        </form>
        @if (run()) { <div class="payroll-result"><div class="result-heading"><div><span class="eyebrow accent">LIQUIDACIÓN GUARDADA</span><strong>{{ run()?.periodStart | date:'mediumDate' }} — {{ run()?.periodEnd | date:'mediumDate' }}</strong></div><span class="active-pill">{{ run()?.status }}</span></div><div class="summary-total"><span>Total neto</span><strong>{{ run()?.total | currency:'COP':'symbol-narrow':'1.0-0' }}</strong></div><div class="table-wrap result-table"><table><thead><tr><th>EMPLEADO</th><th>BRUTO</th><th>DEDUCCIONES</th><th>NETO</th></tr></thead><tbody>@for (item of run()?.items; track item.employeeId) { <tr><td>{{ item.employeeName }}</td><td>{{ item.grossAmount | currency:'COP':'symbol-narrow':'1.0-0' }}</td><td>{{ item.deductions | currency:'COP':'symbol-narrow':'1.0-0' }}</td><td class="money">{{ item.netAmount | currency:'COP':'symbol-narrow':'1.0-0' }}</td></tr> }</tbody></table></div></div> }
      </section>
    </div>
  `,
})
export class PayrollPage implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly http = inject(HttpClient);
  protected readonly employees = signal<Employee[]>([]);
  protected readonly loading = signal(true);
  protected readonly showEmployeeForm = signal(false);
  protected readonly employeeBusy = signal(false);
  protected readonly employeeMessage = signal('');
  protected readonly employeeError = signal(false);
  protected readonly employeeErrors = signal<Record<string, string>>({});
  protected readonly payrollBusy = signal(false);
  protected readonly payrollMessage = signal('');
  protected readonly payrollError = signal(false);
  protected readonly payrollErrors = signal<Record<string, string>>({});
  protected readonly run = signal<PayrollRun | null>(null);
  protected readonly employeeForm = this.fb.nonNullable.group({ documentNumber: ['', [Validators.required, Validators.maxLength(50)]], firstName: ['', [Validators.required, Validators.maxLength(100)]], lastName: ['', [Validators.required, Validators.maxLength(100)]], baseSalary: [0, [Validators.required, Validators.min(0)]] });
  protected readonly payrollForm = this.fb.nonNullable.group({ periodStart: ['', Validators.required], periodEnd: ['', Validators.required] });

  ngOnInit(): void { this.loadEmployees(); }

  createEmployee(): void {
    if (this.employeeForm.invalid || this.employeeBusy()) return;
    this.employeeBusy.set(true); this.employeeErrors.set({}); this.employeeMessage.set('');
    const payload = { ...this.employeeForm.getRawValue(), baseSalary: Number(this.employeeForm.controls.baseSalary.value) };
    this.http.post<Employee>('/api/employees', payload).subscribe({
      next: () => { this.employeeBusy.set(false); this.employeeMessage.set('Empleado agregado.'); this.employeeError.set(false); this.employeeForm.reset({ documentNumber: '', firstName: '', lastName: '', baseSalary: 0 }); this.showEmployeeForm.set(false); this.loadEmployees(); },
      error: (error: unknown) => { this.employeeBusy.set(false); this.employeeErrors.set(apiFieldErrors(error)); this.employeeMessage.set(apiDetail(error, 'No se pudo guardar el empleado.')); this.employeeError.set(true); },
    });
  }

  liquidate(): void {
    if (this.payrollForm.invalid || this.payrollBusy()) return;
    this.payrollBusy.set(true); this.payrollErrors.set({}); this.payrollMessage.set(''); this.run.set(null);
    this.http.post<PayrollRun>('/api/payroll-runs', this.payrollForm.getRawValue()).subscribe({
      next: (result) => { this.payrollBusy.set(false); this.run.set(result); this.payrollMessage.set('Liquidación calculada y guardada.'); this.payrollError.set(false); },
      error: (error: unknown) => { this.payrollBusy.set(false); this.payrollErrors.set(apiFieldErrors(error)); this.payrollMessage.set(apiDetail(error, 'No se pudo liquidar el periodo.')); this.payrollError.set(true); },
    });
  }

  private loadEmployees(): void {
    this.loading.set(true);
    this.http.get<Employee[]>('/api/employees').subscribe({ next: (employees) => { this.employees.set(employees); this.loading.set(false); }, error: () => { this.loading.set(false); this.employeeMessage.set('No se pudo cargar la lista de empleados.'); this.employeeError.set(true); } });
  }
}
