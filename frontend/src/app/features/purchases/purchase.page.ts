import { CurrencyPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormArray, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Product } from '../products/product.models';
import { ProductService } from '../products/product.service';
import { apiDetail, apiFieldErrors } from '../../core/api/api-error';
import { HttpClient } from '@angular/common/http';

interface PurchaseResponse { id: string; purchasedAt: string; total: number; items: { productId: string; productName: string; quantity: number; unitPrice: number; subtotal: number }[] }

@Component({
  standalone: true,
  imports: [CurrencyPipe, ReactiveFormsModule],
  template: `
    <div class="page-heading"><div><span class="eyebrow accent">ABASTECIMIENTO</span><h1>Nueva compra</h1><p>Registra la recepción y actualiza existencias en un solo paso.</p></div><div class="heading-stat"><span class="stat-icon stat-green">↙</span><div><strong>{{ products().length }}</strong><small>productos disponibles</small></div></div></div>
    <div class="purchase-layout">
      <section class="panel purchase-main">
        <div class="section-head"><div><h2>Detalle de compra</h2><p class="muted">Agrega cada producto recibido.</p></div><span class="step-badge">PASO 01</span></div>
        @if (message()) { <div class="notice" [class.notice-error]="isError()" role="alert">{{ message() }}</div> }
        <form [formGroup]="form" (ngSubmit)="submit()">
          <div class="purchase-lines" formArrayName="items">
            @for (item of items.controls; track $index; let i = $index) {
              <div class="purchase-line" [formGroupName]="i">
                <div class="line-number">{{ (i + 1).toString().padStart(2, '0') }}</div>
                <label class="line-product">Producto<select formControlName="productId" (change)="selectProduct(i)"><option value="">Seleccionar producto</option>@for (product of products(); track product.id) { <option [value]="product.id">{{ product.name }} · {{ product.sku }}</option> }</select>@if (fieldErrors()['items[' + i + '].productId']) { <small class="field-error">{{ fieldErrors()['items[' + i + '].productId'] }}</small> }</label>
                <label class="line-quantity">Cantidad<input type="number" min="1" formControlName="quantity" />@if (fieldErrors()['items[' + i + '].quantity']) { <small class="field-error">{{ fieldErrors()['items[' + i + '].quantity'] }}</small> }</label>
                <label class="line-price">Precio unitario<input type="number" min="0" step="0.01" formControlName="unitPrice" />@if (fieldErrors()['items[' + i + '].unitPrice']) { <small class="field-error">{{ fieldErrors()['items[' + i + '].unitPrice'] }}</small> }</label>
                <button class="icon-button remove-line" type="button" [disabled]="items.length === 1" aria-label="Quitar producto" (click)="removeItem(i)">×</button>
              </div>
            }
          </div>
          <button class="button button-outline add-line" type="button" (click)="addItem()"><span>＋</span> Agregar producto</button>
          @if (fieldErrors()['items']) { <small class="field-error">{{ fieldErrors()['items'] }}</small> }
          <div class="form-divider"></div>
          <div class="submit-row"><div><strong>Verifica cantidades y precios</strong><small>La compra y sus movimientos se registran juntos.</small></div><button class="button button-primary" type="submit" [disabled]="form.invalid || busy() || products().length === 0">{{ busy() ? 'Registrando…' : 'Registrar compra' }} <span>→</span></button></div>
        </form>
      </section>
      <aside class="purchase-aside">
        <section class="panel summary-card"><div class="summary-icon">◷</div><span class="eyebrow accent">RESUMEN</span><h2>Recepción de compra</h2><p>Al registrar, el sistema incrementa las existencias y guarda el movimiento de inventario.</p><div class="summary-rule"></div><div class="summary-count"><span>Productos en esta compra</span><strong>{{ items.length }}</strong></div><div class="summary-count"><span>Unidades recibidas</span><strong>{{ unitCount }}</strong></div><div class="summary-total"><span>Total estimado</span><strong>{{ total | currency:'COP':'symbol-narrow':'1.0-0' }}</strong></div></section>
        @if (receipt()) { <section class="panel receipt-card"><span class="receipt-check">✓</span><span class="eyebrow accent">COMPRA REGISTRADA</span><h3>Recepción completada</h3><p>Referencia {{ receipt()?.id?.slice(0, 8) }}</p><div class="summary-total"><span>Total</span><strong>{{ receipt()?.total | currency:'COP':'symbol-narrow':'1.0-0' }}</strong></div></section> }
      </aside>
    </div>
  `,
})
export class PurchasePage implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly http = inject(HttpClient);
  private readonly productsApi = inject(ProductService);
  protected readonly products = signal<Product[]>([]);
  protected readonly message = signal('');
  protected readonly isError = signal(false);
  protected readonly fieldErrors = signal<Record<string, string>>({});
  protected readonly busy = signal(false);
  protected readonly receipt = signal<PurchaseResponse | null>(null);
  protected readonly form = this.fb.group({ items: this.fb.array([this.newItem()]) });
  protected get items(): FormArray { return this.form.controls.items; }
  protected get unitCount(): number { return this.items.controls.reduce((sum, control) => sum + (Number(control.get('quantity')?.value) || 0), 0); }
  protected get total(): number { return this.items.controls.reduce((sum, control) => sum + (Number(control.get('quantity')?.value) || 0) * (Number(control.get('unitPrice')?.value) || 0), 0); }

  ngOnInit(): void {
    this.productsApi.list('', '', 0, 100).subscribe({ next: (result) => this.products.set(result.content), error: () => { this.message.set('No se pudieron cargar los productos.'); this.isError.set(true); } });
  }

  addItem(): void { this.items.push(this.newItem()); }
  removeItem(index: number): void { if (this.items.length > 1) this.items.removeAt(index); }
  selectProduct(index: number): void {
    const id = this.items.at(index).get('productId')?.value;
    const product = this.products().find((item) => item.id === id);
    if (product) this.items.at(index).get('unitPrice')?.setValue(product.unitPrice);
  }

  submit(): void {
    if (this.form.invalid || this.busy()) return;
    this.busy.set(true); this.message.set(''); this.fieldErrors.set({}); this.receipt.set(null);
    const items = this.items.getRawValue().map((item) => ({ productId: item.productId, quantity: Number(item.quantity), unitPrice: Number(item.unitPrice) }));
    this.http.post<PurchaseResponse>('/api/purchases', { items }).subscribe({
      next: (response) => { this.busy.set(false); this.receipt.set(response); this.message.set('Compra registrada y existencias actualizadas.'); this.isError.set(false); this.form.setControl('items', this.fb.array([this.newItem()])); },
      error: (error: unknown) => { this.busy.set(false); this.fieldErrors.set(apiFieldErrors(error)); this.message.set(apiDetail(error, 'No se pudo registrar la compra.')); this.isError.set(true); },
    });
  }

  private newItem() { return this.fb.nonNullable.group({ productId: ['', Validators.required], quantity: [1, [Validators.required, Validators.min(1)]], unitPrice: [0, [Validators.required, Validators.min(0)]] }); }
}
