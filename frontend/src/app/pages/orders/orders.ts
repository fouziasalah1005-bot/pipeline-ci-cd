import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Order } from '../../models/order.model';
import { Product } from '../../models/product.model';
import { apiErrorMessage } from '../../services/api-error';
import { OrderService } from '../../services/order.service';
import { ProductService } from '../../services/product.service';

// Cette page consomme LES DEUX API :
//  - order-service   : lister / créer / supprimer des commandes
//  - product-service : remplir la liste déroulante et afficher le nom des produits
@Component({
  selector: 'app-orders',
  imports: [ReactiveFormsModule, CurrencyPipe, DatePipe],
  templateUrl: './orders.html',
})
export class Orders implements OnInit {
  private readonly orderService = inject(OrderService);
  private readonly productService = inject(ProductService);
  private readonly fb = inject(NonNullableFormBuilder);

  protected readonly orders = signal<Order[]>([]);
  protected readonly products = signal<Product[]>([]);
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);

  // Dictionnaire id -> nom, recalculé automatiquement quand `products` change.
  protected readonly productNames = computed(
    () => new Map(this.products().map((p) => [p.id, p.name])),
  );

  protected readonly form = this.fb.group({
    productId: [0, [Validators.required, Validators.min(1)]],
    quantity: [1, [Validators.required, Validators.min(1)]],
  });

  ngOnInit(): void {
    this.loadProducts();
    this.load();
  }

  protected loadProducts(): void {
    this.productService.getAll().subscribe({
      next: (data) => this.products.set(data),
      error: () => this.products.set([]), // la page reste utilisable sans le product-service
    });
  }

  protected load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.orderService.getAll().subscribe({
      next: (data) => {
        this.orders.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(apiErrorMessage(err, 'Impossible de charger les commandes (order-service, port 8082)'));
        this.loading.set(false);
      },
    });
  }

  protected refresh(): void {
    this.loadProducts();
    this.load();
  }

  protected save(): void {
    if (this.form.invalid) return;
    const { productId, quantity } = this.form.getRawValue();
    // Number() car la valeur d'un <select> HTML arrive sous forme de texte.
    this.orderService.create({ productId: Number(productId), quantity }).subscribe({
      next: () => {
        this.form.reset();
        this.load();
      },
      error: (err) => this.error.set(apiErrorMessage(err, 'Échec de la création de la commande')),
    });
  }

  protected remove(id: number): void {
    this.orderService.delete(id).subscribe({
      next: () => this.load(),
      error: (err) => this.error.set(apiErrorMessage(err, 'Échec de la suppression de la commande')),
    });
  }
}
