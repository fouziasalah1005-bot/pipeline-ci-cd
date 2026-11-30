// Forme d'une commande telle que renvoyée par le order-service (JSON).
export interface Order {
  id: number;
  productId: number; // référence vers un produit du product-service
  quantity: number;
  unitPrice: number; // prix unitaire figé au moment de la commande
  totalPrice: number;
  status: string; // ex. CREATED
  createdAt: string; // date ISO 8601
}

// Ce que le front envoie pour passer une commande.
export interface OrderRequest {
  productId: number;
  quantity: number;
}
