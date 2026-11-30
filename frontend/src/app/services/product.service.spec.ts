import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../environments/environment';
import { ProductService } from './product.service';

describe('ProductService', () => {
  let service: ProductService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ProductService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('getAll() envoie un GET vers le product-service', () => {
    service.getAll().subscribe((products) => expect(products.length).toBe(1));
    const req = http.expectOne(environment.productApiUrl);
    expect(req.request.method).toBe('GET');
    req.flush([{ id: 1, name: 'Stylo', description: '', price: 2, quantity: 10 }]);
  });
});
