// Forme d'un produit telle que renvoyée par le product-service (JSON).
export interface Product {
  id: number;
  name: string;
  description: string;
  price: number;
  quantity: number; // stock disponible
}

// Ce que le front envoie pour créer / modifier un produit (sans id : c'est le backend qui le génère).
export type ProductRequest = Omit<Product, 'id'>;
