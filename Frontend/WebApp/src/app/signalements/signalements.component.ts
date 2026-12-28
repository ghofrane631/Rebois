import { Component, OnInit } from '@angular/core';
import { AuthService } from '../auth/auth.service';
import { ForetService } from '../services/foret.service';
import { SignalementService } from '../services/signalement.service';
import { NouveauSignalement, Secteur, Signalement } from '../models/models';
import { messageErreur } from '../partage/erreur';

@Component({ selector: 'app-signalements', templateUrl: './signalements.component.html' })
export class SignalementsComponent implements OnInit {
  signalements: Signalement[] = [];
  secteurs: Secteur[] = [];
  types = ['FEU', 'FUMEE', 'BRAISES'];
  nouveau: NouveauSignalement = { type: 'FEU', latitude: 36.44, longitude: 10.1, intensite: 4, description: '' };
  erreur = '';
  succes = '';

  constructor(public auth: AuthService, private service: SignalementService, private foret: ForetService) { }

  ngOnInit(): void {
    this.charger();
    this.foret.secteurs().subscribe(l => this.secteurs = l);
  }

  charger(): void {
    this.service.lister().subscribe({ next: p => this.signalements = p.content, error: e => this.echec(e) });
  }

  /** Remplit la position GPS avec le centre du secteur choisi. */
  placer(secteur: Secteur): void {
    this.nouveau.latitude = secteur.latitude;
    this.nouveau.longitude = secteur.longitude;
  }

  signaler(): void {
    this.service.signaler(this.nouveau).subscribe({
      next: () => { this.reussite('Feu signalé. Un garde doit maintenant le confirmer.'); this.nouveau.description = ''; },
      error: e => this.echec(e)
    });
  }

  confirmer(s: Signalement): void {
    this.service.confirmer(s.id).subscribe({
      next: () => this.reussite("Feu confirmé. Un incident va s'ouvrir tout seul dans quelques secondes (page Incidents)."),
      error: e => this.echec(e)
    });
  }

  fausseAlerte(s: Signalement): void {
    this.service.fausseAlerte(s.id).subscribe({ next: () => this.reussite('Signalement classé en fausse alerte.'), error: e => this.echec(e) });
  }

  aTraiter(s: Signalement): boolean {
    return s.statut === 'SIGNALE' || s.statut === 'SECTEUR_A_VERIFIER';
  }

  nomSecteur(id?: number): string {
    return this.secteurs.find(s => s.id === id)?.nom ?? (id ? `Secteur ${id}` : '—');
  }

  private reussite(texte: string): void { this.erreur = ''; this.succes = texte; this.charger(); }
  private echec(e: any): void { this.succes = ''; this.erreur = messageErreur(e); }
}
