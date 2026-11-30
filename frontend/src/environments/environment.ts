// Configuration de PRODUCTION (utilisée par `ng build`).
// En production, le front et les API seront servis derrière le même domaine
// (reverse proxy), donc on utilise des chemins relatifs.
export const environment = {
  production: true,
  productApiUrl: '/api/products',
  orderApiUrl: '/api/orders',
};
