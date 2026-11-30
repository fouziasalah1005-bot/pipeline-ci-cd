import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { environment } from '../../../environments/environment';
import { Orders } from './orders';

/**
 * Test d'INTÉGRATION de la page Commandes : vraie page + vrais OrderService/ProductService + vrai HttpClient.
 * Vérifie que la page appelle bien LES DEUX API et respecte leur contrat JSON.
 */
describe('Orders (intégration HTTP)', () => {
  const productUrl = environment.productApiUrl;
  const orderUrl = environment.orderApiUrl;
  const KEYBOARD = { id: 1, name: 'Clavier mécanique', description: '', price: 89.9, quantity: 25 };
  const ORDER = {
    id: 1,
    productId: 1,
    quantity: 2,
    unitPrice: 89.9,
    totalPrice: 179.8,
    status: 'CREATED',
    createdAt: '2026-11-30T14:35:37Z',
  };

  let fixture: ComponentFixture<Orders>;
  let http: HttpTestingController;
  const page = (): HTMLElement => fixture.nativeElement;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [Orders],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(Orders);
    fixture.detectChanges();

    // Au chargement : GET /api/products (product-service) ET GET /api/orders (order-service).
    http.expectOne({ method: 'GET', url: productUrl }).flush([KEYBOARD]);
    http.expectOne({ method: 'GET', url: orderUrl }).flush([ORDER]);
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  it('croise les deux API : la commande affiche le nom du produit', () => {
    const row = page().querySelector('tbody tr')!;
    expect(row.textContent).toContain('Clavier mécanique');
    expect(row.textContent).toContain('CREATED');
  });

  it('envoie POST /api/orders avec { productId, quantity } et affiche le detail d’une erreur 409', () => {
    const select = page().querySelector<HTMLSelectElement>('select')!;
    select.value = '1';
    select.dispatchEvent(new Event('change'));
    const quantity = page().querySelector<HTMLInputElement>('[formControlName="quantity"]')!;
    quantity.value = '50';
    quantity.dispatchEvent(new Event('input'));
    page().querySelector('form')!.dispatchEvent(new Event('submit'));

    const post = http.expectOne({ method: 'POST', url: orderUrl });
    expect(post.request.body).toEqual({ productId: 1, quantity: 50 }); // productId numérique, pas de prix
    post.flush(
      { status: 409, title: 'Stock insuffisant', detail: 'Stock insuffisant pour « Clavier mécanique » : 25 disponible(s), 50 demandé(s)' },
      { status: 409, statusText: 'Conflict' },
    );
    fixture.detectChanges();

    expect(page().querySelector('.error')?.textContent).toContain('25 disponible(s), 50 demandé(s)');
  });

  it('envoie DELETE /api/orders/{id}', () => {
    Array.from(page().querySelectorAll('button'))
      .find((b) => b.textContent?.trim() === 'Supprimer')!
      .click();

    http.expectOne({ method: 'DELETE', url: `${orderUrl}/1` }).flush(null, { status: 204, statusText: 'No Content' });
    http.expectOne({ method: 'GET', url: orderUrl }).flush([]);
    fixture.detectChanges();
    expect(page().textContent).toContain('Aucune commande.');
  });
});
