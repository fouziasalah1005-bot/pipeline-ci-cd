import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../environments/environment';
import { OrderService } from './order.service';

describe('OrderService', () => {
  const url = environment.orderApiUrl;
  let service: OrderService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(OrderService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('getAll() envoie un GET vers le order-service', () => {
    service.getAll().subscribe((orders) => expect(orders).toEqual([]));
    const req = http.expectOne(url);
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });

  it('create() envoie un POST avec le corps de la commande', () => {
    service.create({ productId: 1, quantity: 2 }).subscribe();
    const req = http.expectOne(url);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ productId: 1, quantity: 2 });
    req.flush({ id: 1, productId: 1, quantity: 2, unitPrice: 2, totalPrice: 4, status: 'CREATED', createdAt: '' });
  });

  it('delete() envoie un DELETE vers /{id}', () => {
    service.delete(7).subscribe();
    expect(http.expectOne(`${url}/7`).request.method).toBe('DELETE');
  });
});
