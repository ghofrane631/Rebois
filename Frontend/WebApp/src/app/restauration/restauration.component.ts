import { Component, OnDestroy, OnInit } from '@angular/core';
import { AuthService } from '../auth/auth.service';
import { RestaurationService } from '../services/restauration.service';
import { ZoneSinistree } from '../models/models';
import { messageErreur } from '../partage/erreur';

@Component({ selector: 'app-restauration', templateUrl: './restauration.component.html' })
export class RestaurationComponent implements OnInit, OnDestroy {
  zones: ZoneSinistree[] = [];
  choisieId?: number;
  evaluation = { arbresPerdus: 500, etatSol: 'DEGRADE', risqueErosion: false, gravite: 'MOYENNE' };
  budget = 50000;
  couverture = 40;
  erreur = '';
  succes = '';
  private minuterie?: ReturnType<typeof setInterval>;

  constructor(public auth: AuthService, private service: RestaurationService) { }

  /** La liste se recharge toutes les 5 secondes : une zone arrive toute seule après la clôture d'un incident. */
  ngOnInit(): void {
    this.charger();
    this.minuterie = setInterval(() => this.charger(), 5000);
  }

  ngOnDestroy(): void { clearInterval(this.minuterie); }

  charger(): void {
    this.service.zones().subscribe({ next: l => this.zones = l.sort((a, b) => b.id - a.id), error: e => this.echec(e) });
  }

  get choisie(): ZoneSinistree | undefined {
    return this.zones.find(z => z.id === this.choisieId);
  }

  derniereCouverture(z: ZoneSinistree): string {
    return z.suivis.length ? `${Math.max(...z.suivis.map(s => s.couverturePct))} %` : '—';
  }

  evaluer(z: ZoneSinistree): void {
    this.service.evaluer(z.id, this.evaluation).subscribe({ next: () => this.reussite('Dégâts évalués.'), error: e => this.echec(e) });
  }

  planifier(z: ZoneSinistree): void {
    this.service.creerPlan(z.id, this.budget).subscribe({
      next: r => this.reussite(`Plan créé. Végétation à replanter, lue dans Forêt : ${r.plan?.vegetationCible ?? 'à compléter'}.`),
      error: e => this.echec(e)
    });
  }

  suivre(z: ZoneSinistree): void {
    this.service.ajouterSuivi(z.id, this.couverture, this.auth.nom).subscribe({
      next: r => this.reussite(r.statut === 'RESTAUREE' ? 'Zone restaurée ! Forêt va remettre le secteur à « Intact ».' : 'Suivi ajouté.'),
      error: e => this.echec(e)
    });
  }

  private reussite(texte: string): void { this.erreur = ''; this.succes = texte; this.charger(); }
  private echec(e: any): void { this.succes = ''; this.erreur = messageErreur(e); }
}
