export const environment = {
  // Toutes les demandes passent par la Gateway (port 8080). Nginx (Docker) ou proxy.conf.json (npm start)
  // transmet /api à la Gateway.
  apiUrl: '/api',
  keycloak: { url: 'http://localhost:8180', realm: 'forest-fire-watch', clientId: 'ffw-web' }
};
