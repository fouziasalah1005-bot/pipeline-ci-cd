// Configuration de PRODUCTION (utilisée par `ng build`, donc par l'image Docker).
// Le navigateur appelle directement chaque backend : ce sont leurs adresses PUBLIQUES sur le cloud.
export const environment = {
  production: true,
  productApiUrl: 'http://product-service.check-consulting.net/api/products', // product-service
  orderApiUrl: 'http://order-service.check-consulting.net/api/orders', // order-service
};
