import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { Order } from '../../models/order.model';
import { Product } from '../../models/product.model';
import { OrderService } from '../../services/order.service';
import { ProductService } from '../../services/product.service';
import { Orders } from './orders';

/** Test UNITAIRE de la page Commandes : OrderService et ProductService sont simulés (aucun HTTP). */
describe('Orders (unitaire)', () => {
  const KEYBOARD: Product = { id: 1, name: 'Clavier', description: '', price: 89.9, quantity: 25 };
  const ORDER: Order = {
    id: 7,
    productId: 1,
    quantity: 2,
    unitPrice: 89.9,
    totalPrice: 179.8,
    status: 'CREATED',
    createdAt: '2026-11-30T10:00:00Z',
  };

  let fixture: ComponentFixture<Orders>;
  let orderService: { getAll: ReturnType<typeof vi.fn>; create: ReturnType<typeof vi.fn>; delete: ReturnType<typeof vi.fn> };
  let productService: { getAll: ReturnType<typeof vi.fn> };

  const page = (): HTMLElement => fixture.nativeElement;
  const rows = () => page().querySelectorAll('tbody tr');
  const button = (label: string) =>
    Array.from(page().querySelectorAll('button')).find((b) => b.textContent?.trim() === label)!;
  const fillOrder = (productId: string, quantity: string) => {
    const select = page().querySelector<HTMLSelectElement>('select')!;
    select.value = productId;
    select.dispatchEvent(new Event('change'));
    const input = page().querySelector<HTMLInputElement>('[formControlName="quantity"]')!;
    input.value = quantity;
    input.dispatchEvent(new Event('input'));
    page().querySelector('form')!.dispatchEvent(new Event('submit'));
    fixture.detectChanges();
  };

  function render() {
    fixture = TestBed.createComponent(Orders);
    fixture.detectChanges(); // ngOnInit -> loadProducts() + load()
    fixture.detectChanges(); // affiche les options du <select> chargées
  }

  beforeEach(() => {
    orderService = {
      getAll: vi.fn(() => of([ORDER])),
      create: vi.fn(() => of(ORDER)),
      delete: vi.fn(() => of(undefined)),
    };
    productService = { getAll: vi.fn(() => of([KEYBOARD])) };
    TestBed.configureTestingModule({
      imports: [Orders],
      providers: [
        { provide: OrderService, useValue: orderService },
        { provide: ProductService, useValue: productService },
      ],
    });
  });

  it('affiche les commandes avec le nom du produit (croisement des deux API)', () => {
    render();
    expect(rows().length).toBe(1);
    expect(rows()[0].textContent).toContain('Clavier');
    expect(rows()[0].textContent).toContain('CREATED');
  });

  it('affiche "Produit #id" si le produit est inconnu', () => {
    productService.getAll.mockReturnValue(of([]));
    render();
    expect(rows()[0].textContent).toContain('Produit #1');
  });

  it('reste utilisable si le product-service est indisponible', () => {
    productService.getAll.mockReturnValue(throwError(() => new HttpErrorResponse({ status: 0 })));
    render();
    expect(page().querySelector('.hint')).not.toBeNull();
    expect(rows().length).toBe(1);
  });

  it('affiche une erreur si le order-service est indisponible', () => {
    orderService.getAll.mockReturnValue(throwError(() => new HttpErrorResponse({ status: 0 })));
    render();
    expect(page().querySelector('.error')?.textContent).toContain('service injoignable');
  });

  it('passe une commande avec un productId numérique', () => {
    render();
    fillOrder('1', '3');

    expect(orderService.create).toHaveBeenCalledWith({ productId: 1, quantity: 3 });
    expect(orderService.getAll).toHaveBeenCalledTimes(2);
  });

  it('affiche le message du backend en cas de stock insuffisant', () => {
    orderService.create.mockReturnValue(
      throwError(() => new HttpErrorResponse({ status: 409, error: { detail: 'Stock insuffisant pour « Clavier »' } })),
    );
    render();
    fillOrder('1', '50');

    expect(page().querySelector('.error')?.textContent).toContain('Stock insuffisant pour « Clavier »');
  });

  it('supprime une commande puis recharge la liste', () => {
    render();
    button('Supprimer').click();
    fixture.detectChanges();

    expect(orderService.delete).toHaveBeenCalledWith(7);
    expect(orderService.getAll).toHaveBeenCalledTimes(2);
  });

  it('affiche le message si la suppression échoue', () => {
    orderService.delete.mockReturnValue(throwError(() => new HttpErrorResponse({ status: 404, error: null })));
    render();
    button('Supprimer').click();
    fixture.detectChanges();

    expect(page().querySelector('.error')?.textContent).toContain('Échec de la suppression de la commande');
  });

  it('le bouton Rafraîchir recharge les deux API', () => {
    render();
    button('Rafraîchir').click();

    expect(productService.getAll).toHaveBeenCalledTimes(2);
    expect(orderService.getAll).toHaveBeenCalledTimes(2);
  });
});
