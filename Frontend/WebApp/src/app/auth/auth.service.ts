import { Injectable } from '@angular/core';
import Keycloak from 'keycloak-js';
import { environment } from '../../environments/environment';
import { Role } from '../models/models';

/** Connexion avec Keycloak : l'application ne voit jamais le mot de passe, elle reçoit seulement un jeton. */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private keycloak = new Keycloak(environment.keycloak);

  /** Appelé au démarrage : si l'utilisateur n'est pas connecté, Keycloak affiche sa page de connexion. */
  demarrer(): Promise<boolean> {
    return this.keycloak.init({ onLoad: 'login-required', pkceMethod: 'S256', checkLoginIframe: false });
  }

  /** Jeton valide pour appeler la Gateway. Il dure 5 minutes : on le renouvelle avant la fin. */
  async jeton(): Promise<string> {
    try {
      await this.keycloak.updateToken(30);
    } catch {
      await this.keycloak.login();   // session terminée : retour à la page de connexion
    }
    return this.keycloak.token ?? '';
  }

  get nom(): string {
    return this.keycloak.tokenParsed?.['preferred_username'] ?? '';
  }

  get role(): string {
    return this.keycloak.realmAccess?.roles.find(r => ['ADMIN', 'GARDE', 'PROTECTION_CIVILE', 'BENEVOLE'].includes(r)) ?? '';
  }

  /** Vrai si l'utilisateur a un de ces rôles. Sert à afficher les bons boutons ; la vraie sécurité est dans le backend. */
  a(...roles: Role[]): boolean {
    return roles.some(r => this.keycloak.hasRealmRole(r));
  }

  /** Ferme la session dans Keycloak, puis recharge l'application (retour à la page de connexion). */
  async deconnexion(): Promise<void> {
    const url = `${environment.keycloak.url}/realms/${environment.keycloak.realm}/protocol/openid-connect/logout`;
    const corps = new URLSearchParams({
      client_id: environment.keycloak.clientId,
      refresh_token: this.keycloak.refreshToken ?? ''
    });
    try {
      await fetch(url, { method: 'POST', body: corps });
    } finally {
      window.location.assign('/');
    }
  }
}
