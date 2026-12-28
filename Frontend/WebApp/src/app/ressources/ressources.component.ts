import { Component, OnDestroy, OnInit } from '@angular/core';
import { AuthService } from '../auth/auth.service';
import { RessourceService } from '../services/ressource.service';
import { NouvelleReservation, NouvelleRessource, Reservation, Ressource } from '../models/models';
import { messageErreur } from '../partage/erreur';

@Component({ selector: 'app-ressources', templateUrl: './ressources.component.html' })
export class RessourcesComponent implements OnInit, OnDestroy {
  types = ['CAMION_CITERNE', 'EQUIPE_AU_SOL', 'HELICOPTERE', 'BULLDOZER'];
  ressources: Ressource[] = [];
  reservations?: Reservation[];
  filtre = '';
  nouvelle: NouvelleRessource = { type: 'CAMION_CITERNE', uniteId: 1, gouvernorat: 'Zaghouan', latitude: 36.4029, longitude: 10.1429 };
  demande: NouvelleReservation = { incidentId: 9001, type: 'CAMION_CITERNE', nombre: 1, lat: 36.42, lng: 10.08 };
  erreur = '';
  succes = '';
  private minuterie?: ReturnType<typeof setInterval>;

  constructor(public auth: AuthService, private service: RessourceService) { }

  /** La liste se recharge toutes les 5 secondes : on voit les véhicules se libérer tout seuls (RabbitMQ). */
  ngOnInit(): void {
    this.charger();
    this.minuterie = setInterval(() => this.charger(), 5000);
  }

  ngOnDestroy(): void { clearInterval(this.minuterie); }

  charger(): void {
    this.service.lister().subscribe({ next: l => this.ressources = l, error: e => this.echec(e) });
    if (this.reservations) { this.voirReservations(); }
  }

  get affichees(): Ressource[] {
    return this.ressources.filter(r => !this.filtre || r.statut === this.filtre);
  }

  ajouter(): void {
    this.service.ajouter(this.nouvelle).subscribe({
      next: r => this.reussite(`Véhicule n° ${r.id} ajouté. La caserne ${r.uniteId} existe bien dans User.`), error: e => this.echec(e)
    });
  }

  changerStatut(r: Ressource, statut: string): void {
    this.service.changerStatut(r.id, statut).subscribe({ next: () => this.reussite(`Véhicule n° ${r.id} mis à jour.`), error: e => this.echec(e) });
  }

  reserver(): void {
    this.reservations = [];
    this.service.reserver(this.demande).subscribe({
      next: () => this.reussite(`Réservation faite pour l'incident ${this.demande.incidentId}.`), error: e => this.echec(e)
    });
  }

  voirReservations(): void {
    this.service.reservations(this.demande.incidentId).subscribe({ next: l => this.reservations = l, error: e => this.echec(e) });
  }

  liberer(r: Reservation): void {
    this.service.liberer(r.id).subscribe({ next: () => this.reussite('Véhicule libéré.'), error: e => this.echec(e) });
  }

  private reussite(texte: string): void { this.erreur = ''; this.succes = texte; this.charger(); }
  private echec(e: any): void { this.succes = ''; this.erreur = messageErreur(e); }
}
