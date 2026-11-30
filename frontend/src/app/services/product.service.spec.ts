import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../environments/environment';
import { ProductService } from './product.service';

describe('ProductService', () => {
  const url = environment.productApiUrl;
  const product = { name: 'Stylo', description: '', price: 2, quantity: 10 };
  let service: ProductService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ProductService);
    http = TestBed.inject(HttpTestingController);
  });

  // Vérifie qu'aucune requête inattendue n'a été envoyée.
  afterEach(() => http.verify());

  it('getAll() envoie un GET vers le product-service', () => {
    service.getAll().subscribe((products) => expect(products.length).toBe(1));
    const req = http.expectOne(url);
    expect(req.request.method).toBe('GET');
    req.flush([{ id: 1, ...product }]);
  });

  it('getById() envoie un GET vers /{id}', () => {
    service.getById(3).subscribe();
    expect(http.expectOne(`${url}/3`).request.method).toBe('GET');
  });

  it('create() envoie un POST avec le produit', () => {
    service.create(product).subscribe();
    const req = http.expectOne(url);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(product);
  });

  it('update() envoie un PUT vers /{id} avec le produit', () => {
    service.update(3, product).subscribe();
    const req = http.expectOne(`${url}/3`);
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual(product);
  });

  it('delete() envoie un DELETE vers /{id}', () => {
    service.delete(3).subscribe();
    expect(http.expectOne(`${url}/3`).request.method).toBe('DELETE');
  });
});
