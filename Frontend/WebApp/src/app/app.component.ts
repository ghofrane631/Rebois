import { Component } from '@angular/core';
import { AuthService } from './auth/auth.service';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent {
  liens = [
    { route: '/signalements', nom: 'Signalements' },
    { route: '/incidents', nom: 'Incidents' },
    { route: '/ressources', nom: 'Ressources' },
    { route: '/foret', nom: 'Forêt' },
    { route: '/risque', nom: 'Risque' },
    { route: '/restauration', nom: 'Restauration' },
    { route: '/utilisateurs', nom: 'Utilisateurs' }
  ];

  constructor(public auth: AuthService) { }
}
