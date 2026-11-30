import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { environment } from '../../../environments/environment';
import { Products } from './products';

/**
 * Test d'INTÉGRATION de la page Produits : vraie page + vrai ProductService + vrai HttpClient.
 * Seul le réseau est intercepté (HttpTestingController) : on vérifie la requête réellement envoyée
 * au product-service (méthode, URL, JSON) et l'affichage de sa réponse — le contrat d'API côté front.
 */
describe('Products (intégration HTTP)', () => {
  const url = environment.productApiUrl;
  const KEYBOARD = { id: 1, name: 'Clavier mécanique', description: 'AZERTY', price: 89.9, quantity: 25 };

  let fixture: ComponentFixture<Products>;
  let http: HttpTestingController;

  const page = (): HTMLElement => fixture.nativeElement;
  const fill = (control: string, value: string) => {
    const input = page().querySelector<HTMLInputElement>(`[formControlName="${control}"]`)!;
    input.value = value;
    input.dispatchEvent(new Event('input'));
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [Products],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(Products);
    fixture.detectChanges();

    // Au chargement, la page appelle GET /api/products.
    http.expectOne({ method: 'GET', url }).flush([KEYBOARD]);
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  it('affiche les produits renvoyés par GET /api/products', () => {
    expect(page().querySelectorAll('tbody tr').length).toBe(1);
    expect(page().textContent).toContain('Clavier mécanique');
  });

  it('envoie POST /api/products avec le JSON attendu par le backend, puis recharge la liste', () => {
    fill('name', 'Webcam');
    fill('description', '1080p');
    fill('price', '59.9');
    fill('quantity', '12');
    page().querySelector('form')!.dispatchEvent(new Event('submit'));

    const post = http.expectOne({ method: 'POST', url });
    expect(post.request.body).toEqual({ name: 'Webcam', description: '1080p', price: 59.9, quantity: 12 });
    post.flush({ id: 2, name: 'Webcam', description: '1080p', price: 59.9, quantity: 12 }, { status: 201, statusText: 'Created' });

    http.expectOne({ method: 'GET', url }).flush([KEYBOARD, { id: 2, name: 'Webcam', description: '1080p', price: 59.9, quantity: 12 }]);
    fixture.detectChanges();
    expect(page().querySelectorAll('tbody tr').length).toBe(2);
  });

  it('affiche le "detail" d’une erreur 400 (ProblemDetail du backend)', () => {
    fill('name', 'X');
    page().querySelector('form')!.dispatchEvent(new Event('submit'));

    http
      .expectOne({ method: 'POST', url })
      .flush(
        { status: 400, title: 'Données invalides', detail: 'price : Le prix a au maximum 2 décimales' },
        { status: 400, statusText: 'Bad Request' },
      );
    fixture.detectChanges();

    expect(page().querySelector('.error')?.textContent).toContain('Le prix a au maximum 2 décimales');
  });

  it('envoie DELETE /api/products/{id}', () => {
    Array.from(page().querySelectorAll('button'))
      .find((b) => b.textContent?.trim() === 'Supprimer')!
      .click();

    http.expectOne({ method: 'DELETE', url: `${url}/1` }).flush(null, { status: 204, statusText: 'No Content' });
    http.expectOne({ method: 'GET', url }).flush([]);
    fixture.detectChanges();
    expect(page().textContent).toContain('Aucun produit.');
  });
});
