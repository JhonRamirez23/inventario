import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Product, ProductPage, ProductWrite } from './product.models';

@Injectable({ providedIn: 'root' })
export class ProductService {
  private readonly http = inject(HttpClient);

  list(query = '', categoryId = '', page = 0, size = 10): Observable<ProductPage> {
    let params = new HttpParams().set('page', page).set('size', size).set('sort', 'name,asc');
    if (query.trim()) params = params.set('q', query.trim());
    if (categoryId) params = params.set('categoryId', categoryId);
    return this.http.get<ProductPage>('/api/products', { params });
  }

  create(product: ProductWrite): Observable<Product> {
    return this.http.post<Product>('/api/productos', product);
  }

  update(id: string, product: ProductWrite, version: number): Observable<Product> {
    return this.http.put<Product>(`/api/products/${id}`, { ...product, version });
  }
}
