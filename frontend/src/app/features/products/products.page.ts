import { Component, OnInit, inject, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Product, ProductPage, ProductWrite } from './product.models';
import { ProductService } from './product.service';
import { apiDetail, apiFieldErrors } from '../../core/api/api-error';

@Component({
  standalone: true,
  imports: [CurrencyPipe, ReactiveFormsModule],
  template: `
    <div class="page-heading">
      <div><span class="eyebrow accent">INVENTARIO</span><h1>Productos</h1><p>Consulta existencias y mantén actualizada la información de tus productos.</p></div>
      <div class="heading-stat"><span class="stat-icon">▦</span><div><strong>{{ result()?.totalElements ?? 0 }}</strong><small>productos registrados</small></div></div>
    </div>
    <section class="panel">
      <div class="section-head"><div><h2>Catálogo</h2><p class="muted">Filtra y edita los datos del producto.</p></div><div class="section-head-actions"><span class="subtle-tag">{{ result()?.totalElements ?? 0 }} resultados</span><button class="button button-primary" type="button" (click)="create()" [disabled]="!categories().length">Nuevo producto</button></div></div>
      @if (!loading() && !categories().length) { <div class="notice">No hay categorías disponibles para crear productos.</div> }
      <div class="filter-row">
        <label class="search-box"><span>⌕</span><input aria-label="Buscar producto" [value]="query()" (input)="setQuery($any($event.target).value)" placeholder="Buscar por nombre o SKU" /></label>
        <select aria-label="Filtrar por categoría" [value]="categoryId()" (change)="setCategory($any($event.target).value)"><option value="">Todas las categorías</option>@for (category of categories(); track category.id) { <option [value]="category.id">{{ category.name }}</option> }</select>
        <button class="button button-soft" type="button" (click)="load()">Actualizar lista</button>
      </div>
      @if (message()) { <div class="notice" [class.notice-error]="isError()" role="status">{{ message() }} @if (conflict()) { <button class="text-button" type="button" (click)="load()">Recargar productos</button> }</div> }
      @if (loading()) { <div class="empty-state">Cargando catálogo…</div> }
      @else if (result()?.content?.length) {
        <div class="table-wrap"><table><thead><tr><th>PRODUCTO</th><th>CATEGORÍA</th><th>SKU</th><th>PRECIO UNITARIO</th><th>EXISTENCIAS</th><th></th></tr></thead><tbody>
          @for (product of result()?.content; track product.id) {
            <tr><td><div class="product-cell"><span class="product-thumb">{{ product.name.slice(0, 1).toUpperCase() }}</span><div><strong>{{ product.name }}</strong><small>{{ product.description || 'Sin descripción' }}</small></div></div></td><td>{{ product.categoryName }}</td><td><span class="code-chip">{{ product.sku }}</span></td><td class="money">{{ product.unitPrice | currency:'COP':'symbol-narrow':'1.0-0' }}</td><td><span class="stock-pill" [class.stock-low]="product.stock < 10">{{ product.stock }} uds.</span></td><td><button class="button button-small button-soft" type="button" (click)="edit(product)">Editar</button></td></tr>
          }
        </tbody></table></div>
        <div class="table-footer"><span>Mostrando página {{ (result()?.page ?? 0) + 1 }} de {{ result()?.totalPages ?? 1 }}</span><div class="pager"><button class="button button-small button-soft" [disabled]="page() === 0" (click)="changePage(-1)">Anterior</button><button class="button button-small button-soft" [disabled]="page() + 1 >= (result()?.totalPages ?? 0)" (click)="changePage(1)">Siguiente</button></div></div>
      } @else if (!loading()) { <div class="empty-state"><span class="empty-icon">⌕</span><strong>No encontramos productos</strong><span>Prueba con otro filtro.</span></div> }
    </section>
    @if (editorOpen()) {
      <div class="modal-backdrop" (click)="closeEditor()" (keydown.escape)="closeEditor()">
        <section class="dialog panel" role="dialog" aria-modal="true" aria-labelledby="product-editor-title" (click)="$event.stopPropagation()">
          <div class="section-head"><div><span class="eyebrow accent">{{ selected() ? 'ACTUALIZAR CATÁLOGO' : 'AMPLIAR CATÁLOGO' }}</span><h2 id="product-editor-title">{{ selected() ? 'Editar producto' : 'Nuevo producto' }}</h2></div><button class="icon-button" type="button" aria-label="Cerrar" (click)="closeEditor()">×</button></div>
          <form [formGroup]="form" (ngSubmit)="save()" class="form-grid">
            <label>Nombre<input formControlName="name" />@if (fieldErrors()['name']) { <small class="field-error">{{ fieldErrors()['name'] }}</small> }</label>
            <label>SKU<input formControlName="sku" />@if (fieldErrors()['sku']) { <small class="field-error">{{ fieldErrors()['sku'] }}</small> }</label>
            <label>Categoría<select formControlName="categoryId">@for (category of categories(); track category.id) { <option [value]="category.id">{{ category.name }}</option> }</select>@if (fieldErrors()['categoryId']) { <small class="field-error">{{ fieldErrors()['categoryId'] }}</small> }</label>
            <label>Precio unitario<input type="number" min="0" step="0.01" formControlName="unitPrice" />@if (fieldErrors()['unitPrice']) { <small class="field-error">{{ fieldErrors()['unitPrice'] }}</small> }</label>
            <label class="full-width">Descripción<textarea rows="3" formControlName="description"></textarea>@if (fieldErrors()['description']) { <small class="field-error">{{ fieldErrors()['description'] }}</small> }</label>
            @if (editorMessage()) { <div class="notice notice-error full-width">{{ editorMessage() }} @if (conflict() && selected()) { <button class="text-button" type="button" (click)="reloadSelected()">Recargar versión</button> }</div> }
            <div class="dialog-actions full-width"><button class="button button-soft" type="button" (click)="closeEditor()">Cancelar</button><button class="button button-primary" type="submit" [disabled]="form.invalid || saving()">{{ saving() ? 'Guardando…' : selected() ? 'Guardar cambios' : 'Crear producto' }}</button></div>
          </form>
        </section>
      </div>
    }
  `,
})
export class ProductsPage implements OnInit {
  private readonly api = inject(ProductService);
  private readonly fb = inject(FormBuilder);
  protected readonly result = signal<ProductPage | null>(null);
  protected readonly categories = signal<{ id: string; name: string }[]>([]);
  protected readonly query = signal('');
  protected readonly categoryId = signal('');
  protected readonly page = signal(0);
  protected readonly loading = signal(true);
  protected readonly message = signal('');
  protected readonly isError = signal(false);
  protected readonly selected = signal<Product | null>(null);
  protected readonly editorOpen = signal(false);
  protected readonly editorMessage = signal('');
  protected readonly fieldErrors = signal<Record<string, string>>({});
  protected readonly saving = signal(false);
  protected readonly conflict = signal(false);
  protected readonly form = this.fb.nonNullable.group({ categoryId: ['', Validators.required], sku: ['', [Validators.required, Validators.maxLength(80)]], name: ['', [Validators.required, Validators.maxLength(180)]], description: ['', Validators.maxLength(500)], unitPrice: [0, [Validators.required, Validators.min(0)]] });
  private searchTimer?: ReturnType<typeof setTimeout>;

  ngOnInit(): void {
    this.api.list('', '', 0, 100).subscribe({
      next: (page) => { this.categories.set([...new Map(page.content.map((item) => [item.categoryId, { id: item.categoryId, name: item.categoryName }])).values()]); this.load(); },
      error: () => this.load(),
    });
  }

  setQuery(value: string): void { this.query.set(value); clearTimeout(this.searchTimer); this.searchTimer = setTimeout(() => { this.page.set(0); this.load(); }, 250); }
  setCategory(value: string): void { this.categoryId.set(value); this.page.set(0); this.load(); }
  changePage(delta: number): void { this.page.update((value) => value + delta); this.load(); }

  load(): void {
    this.loading.set(true); this.message.set(''); this.conflict.set(false);
    this.api.list(this.query(), this.categoryId(), this.page()).subscribe({
      next: (result) => { this.result.set(result); this.loading.set(false); },
      error: (error: unknown) => { this.loading.set(false); this.isError.set(true); this.message.set(apiDetail(error, 'No se pudo cargar el catálogo.')); },
    });
  }

  edit(product: Product): void {
    this.selected.set(product); this.editorMessage.set(''); this.fieldErrors.set({}); this.conflict.set(false);
    this.editorOpen.set(true);
    this.form.setValue({ categoryId: product.categoryId, sku: product.sku, name: product.name, description: product.description ?? '', unitPrice: product.unitPrice });
  }

  create(): void {
    if (!this.categories().length) return;
    this.selected.set(null); this.editorOpen.set(true); this.editorMessage.set('');
    this.fieldErrors.set({}); this.conflict.set(false);
    this.form.reset({ categoryId: this.categories()[0].id, sku: '', name: '', description: '', unitPrice: 0 });
  }

  closeEditor(): void { this.editorOpen.set(false); this.selected.set(null); }

  reloadSelected(): void {
    const current = this.selected();
    this.load();
    if (!current) return;
    this.api.list(current.name, '', 0, 100).subscribe((page) => {
      const latest = page.content.find((product) => product.id === current.id);
      if (latest) this.edit(latest);
    });
  }

  save(): void {
    const selected = this.selected();
    if (this.form.invalid || this.saving()) return;
    this.saving.set(true); this.fieldErrors.set({}); this.editorMessage.set(''); this.conflict.set(false);
    const value = this.form.getRawValue();
    const payload: ProductWrite = { ...value, description: value.description.trim() || null };
    const request = selected
      ? this.api.update(selected.id, payload, selected.version)
      : this.api.create(payload);
    request.subscribe({
      next: () => {
        this.saving.set(false); this.closeEditor(); this.isError.set(false);
        if (!selected) { this.query.set(''); this.categoryId.set(''); }
        this.page.set(0); this.load();
        this.message.set(selected ? 'Producto actualizado.' : 'Producto creado.');
      },
      error: (error: unknown) => {
        this.saving.set(false); this.fieldErrors.set(apiFieldErrors(error));
        this.conflict.set((error as { status?: number }).status === 409);
        this.editorMessage.set(apiDetail(error, 'No se pudo guardar el producto.'));
      },
    });
  }
}
