import { Routes } from '@angular/router';
import { Orders } from './pages/orders/orders';
import { Products } from './pages/products/products';

// Associe chaque URL du navigateur à une page (composant).
export const routes: Routes = [
  { path: '', redirectTo: 'products', pathMatch: 'full' },
  { path: 'products', component: Products, title: 'Produits' },
  { path: 'orders', component: Orders, title: 'Commandes' },
  { path: '**', redirectTo: 'products' },
];
