import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { Product } from '../../models/product.model';
import { ProductService } from '../../services/product.service';
import { Products } from './products';

/** Test UNITAIRE de la page Produits : le ProductService est simulé (aucun HTTP). */
describe('Products (unitaire)', () => {
  const KEYBOARD: Product = { id: 1, name: 'Clavier', description: 'AZERTY', price: 89.9, quantity: 25 };

  let fixture: ComponentFixture<Products>;
  let productService: {
    getAll: ReturnType<typeof vi.fn>;
    create: ReturnType<typeof vi.fn>;
    update: ReturnType<typeof vi.fn>;
    delete: ReturnType<typeof vi.fn>;
  };

  const page = (): HTMLElement => fixture.nativeElement;
  const rows = () => page().querySelectorAll('tbody tr');
  const button = (label: string) =>
    Array.from(page().querySelectorAll('button')).find((b) => b.textContent?.trim() === label)!;
  const fill = (control: string, value: string) => {
    const input = page().querySelector<HTMLInputElement>(`[formControlName="${control}"]`)!;
    input.value = value;
    input.dispatchEvent(new Event('input'));
  };
  const submit = () => {
    page().querySelector('form')!.dispatchEvent(new Event('submit'));
    fixture.detectChanges();
  };

  beforeEach(() => {
    productService = {
      getAll: vi.fn(() => of([KEYBOARD])),
      create: vi.fn(() => of(KEYBOARD)),
      update: vi.fn(() => of(KEYBOARD)),
      delete: vi.fn(() => of(undefined)),
    };
    TestBed.configureTestingModule({
      imports: [Products],
      providers: [{ provide: ProductService, useValue: productService }],
    });
    fixture = TestBed.createComponent(Products);
    fixture.detectChanges(); // ngOnInit -> load()
  });

  it('affiche les produits renvoyés par le service', () => {
    expect(productService.getAll).toHaveBeenCalledTimes(1);
    expect(rows().length).toBe(1);
    expect(rows()[0].textContent).toContain('Clavier');
  });

  it('affiche le message du backend si le chargement échoue', () => {
    productService.getAll.mockReturnValue(
      throwError(() => new HttpErrorResponse({ status: 500, error: { detail: 'Base indisponible' } })),
    );
    button('Rafraîchir').click();
    fixture.detectChanges();

    expect(page().querySelector('.error')?.textContent).toContain('Base indisponible');
  });

  it('crée un produit avec les valeurs du formulaire puis recharge la liste', () => {
    fill('name', 'Stylo');
    fill('price', '2.5');
    fill('quantity', '10');
    submit();

    expect(productService.create).toHaveBeenCalledWith({ name: 'Stylo', description: '', price: 2.5, quantity: 10 });
    expect(productService.getAll).toHaveBeenCalledTimes(2);
  });

  it('ne soumet rien si le nom est vide', () => {
    expect(button('Ajouter').disabled).toBe(true);
    submit();
    expect(productService.create).not.toHaveBeenCalled();
  });

  it('modifie un produit existant', () => {
    button('Modifier').click();
    fixture.detectChanges();
    expect(page().querySelector('h3')?.textContent).toContain('Modifier le produit #1');

    fill('name', 'Clavier pro');
    submit();

    expect(productService.update).toHaveBeenCalledWith(1, {
      name: 'Clavier pro',
      description: 'AZERTY',
      price: 89.9,
      quantity: 25,
    });
  });

  it('annule la modification', () => {
    button('Modifier').click();
    fixture.detectChanges();
    button('Annuler').click();
    fixture.detectChanges();

    expect(page().querySelector('h3')?.textContent).toContain('Nouveau produit');
  });

  it('affiche le message du backend si l’enregistrement échoue', () => {
    productService.create.mockReturnValue(
      throwError(() => new HttpErrorResponse({ status: 400, error: { detail: 'name : Le nom est obligatoire' } })),
    );
    fill('name', 'X');
    submit();

    expect(page().querySelector('.error')?.textContent).toContain('Le nom est obligatoire');
  });

  it('supprime un produit puis recharge la liste', () => {
    button('Supprimer').click();
    fixture.detectChanges();

    expect(productService.delete).toHaveBeenCalledWith(1);
    expect(productService.getAll).toHaveBeenCalledTimes(2);
  });

  it('affiche le message si la suppression échoue', () => {
    productService.delete.mockReturnValue(throwError(() => new HttpErrorResponse({ status: 404, error: null })));
    button('Supprimer').click();
    fixture.detectChanges();

    expect(page().querySelector('.error')?.textContent).toContain('Échec de la suppression du produit');
  });
});
