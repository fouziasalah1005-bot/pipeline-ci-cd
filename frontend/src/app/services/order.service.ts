import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Order, OrderRequest } from '../models/order.model';

// Seul endroit du front qui parle au order-service.
@Injectable({ providedIn: 'root' })
export class OrderService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = environment.orderApiUrl;

  getAll(): Observable<Order[]> {
    return this.http.get<Order[]>(this.baseUrl); // GET    /api/orders
  }

  create(order: OrderRequest): Observable<Order> {
    return this.http.post<Order>(this.baseUrl, order); // POST   /api/orders
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`); // DELETE /api/orders/{id}
  }
}
