import { Component, OnDestroy, OnInit } from '@angular/core';
import { AuthService } from '../auth/auth.service';
import { IncidentService } from '../services/incident.service';
import { Incident, IncidentDetail, NouveauBilan } from '../models/models';
import { messageErreur } from '../partage/erreur';

@Component({ selector: 'app-incidents', templateUrl: './incidents.component.html' })
export class IncidentsComponent implements OnInit, OnDestroy {
  incidents: Incident[] = [];
  detail?: IncidentDetail;
  bilan: NouveauBilan = { surfaceBruleeHa: 5, dureeMin: 120, cause: '' };
  erreur = '';
  succes = '';
  private minuterie?: ReturnType<typeof setInterval>;

  constructor(public auth: AuthService, private service: IncidentService) { }

  /** La liste se recharge toutes les 5 secondes : on voit l'incident arriver tout seul (RabbitMQ). */
  ngOnInit(): void {
    if (!this.auth.a('GARDE', 'PROTECTION_CIVILE', 'ADMIN')) {
      this.erreur = 'Les incidents sont réservés aux gardes, à la protection civile et à l\'admin.';
      return;
    }
    this.charger();
    this.minuterie = setInterval(() => this.charger(), 5000);
  }

  ngOnDestroy(): void { clearInterval(this.minuterie); }

  charger(): void {
    this.service.lister().subscribe({
      next: l => this.incidents = l.sort((a, b) => b.id - a.id),
      error: e => this.echec(e)
    });
    if (this.detail) { this.ouvrir(this.detail.incident.id); }
  }

  ouvrir(id: number): void {
    this.service.detail(id).subscribe({ next: d => this.detail = d, error: e => this.echec(e) });
  }

  demanderCamion(id: number): void {
    this.service.demanderMoyens(id, 'CAMION_CITERNE', 1).subscribe({
      next: () => this.reussite('Un camion de plus est réservé.'), error: e => this.echec(e)
    });
  }

  maitriser(id: number): void {
    this.service.changerStatut(id, 'MAITRISE').subscribe({
      next: () => this.reussite('Feu maîtrisé. Il reste à remplir le bilan pour clore l\'incident.'), error: e => this.echec(e)
    });
  }

  cloturer(id: number): void {
    this.service.cloturer(id, this.bilan).subscribe({
      next: () => this.reussite('Incident clos. Les autres services sont prévenus : les véhicules vont être libérés tout seuls.'),
      error: e => this.echec(e)
    });
  }

  private reussite(texte: string): void {
    this.erreur = ''; this.succes = texte; this.charger();
  }
  private echec(e: any): void { this.succes = ''; this.erreur = messageErreur(e); }
}
