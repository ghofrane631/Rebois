import { Component, OnInit } from '@angular/core';
import { AuthService } from '../auth/auth.service';
import { UserService } from '../services/user.service';
import { Unite, Utilisateur } from '../models/models';
import { messageErreur } from '../partage/erreur';

@Component({ selector: 'app-utilisateurs', templateUrl: './utilisateurs.component.html' })
export class UtilisateursComponent implements OnInit {
  profil?: Utilisateur;
  profilAbsent = false;
  utilisateurs: Utilisateur[] = [];
  nouveau = { nom: '', email: '', gouvernorat: 'Zaghouan' };
  unite: Unite = { nom: '', gouvernorat: 'Zaghouan', type: 'CASERNE' };
  erreur = '';
  succes = '';

  constructor(public auth: AuthService, private service: UserService) { }

  ngOnInit(): void { this.charger(); }

  charger(): void {
    this.service.monProfil().subscribe({
      next: p => { this.profil = p; this.profilAbsent = false; },
      error: e => e.status === 404 ? this.profilAbsent = true : this.echec(e)   // 404 : pas encore de profil
    });
    if (this.auth.a('ADMIN', 'PROTECTION_CIVILE', 'GARDE')) {
      this.service.lister().subscribe({ next: l => this.utilisateurs = l, error: e => this.echec(e) });
    }
  }

  creerProfil(): void {
    const { nom, email, gouvernorat } = this.nouveau;
    this.service.creerProfil({ nom, email, gouvernorats: [gouvernorat] }).subscribe({
      next: () => this.reussite('Profil créé. Vous recevrez les alertes de ce gouvernorat.'), error: e => this.echec(e)
    });
  }

  creerUnite(): void {
    this.service.creerUnite(this.unite).subscribe({
      next: u => this.reussite(`Caserne « ${u.nom} » créée : son numéro est ${u.id}.`), error: e => this.echec(e)
    });
  }

  private reussite(texte: string): void { this.erreur = ''; this.succes = texte; this.charger(); }
  private echec(e: any): void { this.succes = ''; this.erreur = messageErreur(e); }
}
