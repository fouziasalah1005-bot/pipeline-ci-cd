// Configuration de DÉVELOPPEMENT (utilisée par `ng serve` / `npm start`).
// Chaque microservice Spring Boot tourne sur son propre port en local.
export const environment = {
  production: false,
  productApiUrl: 'http://localhost:8081/api/products', // product-service
  orderApiUrl: 'http://localhost:8082/api/orders', // order-service
};
