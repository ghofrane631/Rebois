import { platformBrowserDynamic } from '@angular/platform-browser-dynamic';
import { AppModule } from './app/app.module';

platformBrowserDynamic().bootstrapModule(AppModule, { ngZoneEventCoalescing: true })
  .catch(err => {
    console.error(err);
    document.querySelector('app-root')!.innerHTML =
      '<p class="chargement">Connexion à Keycloak impossible. Vérifier que le projet est lancé, puis recharger la page.</p>';
  });
