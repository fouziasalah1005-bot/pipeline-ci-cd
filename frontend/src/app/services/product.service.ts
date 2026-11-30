import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Product, ProductRequest } from '../models/product.model';

// Seul endroit du front qui parle au product-service.
@Injectable({ providedIn: 'root' })
export class ProductService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = environment.productApiUrl;

  getAll(): Observable<Product[]> {
    return this.http.get<Product[]>(this.baseUrl); // GET    /api/products
  }

  getById(id: number): Observable<Product> {
    return this.http.get<Product>(`${this.baseUrl}/${id}`); // GET    /api/products/{id}
  }

  create(product: ProductRequest): Observable<Product> {
    return this.http.post<Product>(this.baseUrl, product); // POST   /api/products
  }

  update(id: number, product: ProductRequest): Observable<Product> {
    return this.http.put<Product>(`${this.baseUrl}/${id}`, product); // PUT    /api/products/{id}
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`); // DELETE /api/products/{id}
  }
}
