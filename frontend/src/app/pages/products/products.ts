import { CurrencyPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Product } from '../../models/product.model';
import { apiErrorMessage } from '../../services/api-error';
import { ProductService } from '../../services/product.service';

@Component({
  selector: 'app-products',
  imports: [ReactiveFormsModule, CurrencyPipe],
  templateUrl: './products.html',
})
export class Products implements OnInit {
  private readonly productService = inject(ProductService);
  private readonly fb = inject(NonNullableFormBuilder);

  // État de la page (signals : l'affichage se met à jour quand la valeur change).
  protected readonly products = signal<Product[]>([]);
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly editingId = signal<number | null>(null);

  // Formulaire de création / modification avec ses règles de validation.
  protected readonly form = this.fb.group({
    name: ['', Validators.required],
    description: [''],
    price: [0, [Validators.required, Validators.min(0)]],
    quantity: [0, [Validators.required, Validators.min(0)]],
  });

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.productService.getAll().subscribe({
      next: (data) => {
        this.products.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(apiErrorMessage(err, 'Impossible de charger les produits (product-service, port 8081)'));
        this.loading.set(false);
      },
    });
  }

  protected save(): void {
    if (this.form.invalid) return;
    const payload = this.form.getRawValue();
    const id = this.editingId();
    const request$ =
      id === null ? this.productService.create(payload) : this.productService.update(id, payload);

    request$.subscribe({
      next: () => {
        this.cancelEdit();
        this.load();
      },
      error: (err) => this.error.set(apiErrorMessage(err, "Échec de l'enregistrement du produit")),
    });
  }

  protected edit(product: Product): void {
    this.editingId.set(product.id);
    this.form.setValue({
      name: product.name,
      description: product.description,
      price: product.price,
      quantity: product.quantity,
    });
  }

  protected cancelEdit(): void {
    this.editingId.set(null);
    this.form.reset();
  }

  protected remove(id: number): void {
    this.productService.delete(id).subscribe({
      next: () => this.load(),
      error: (err) => this.error.set(apiErrorMessage(err, 'Échec de la suppression du produit')),
    });
  }
}
