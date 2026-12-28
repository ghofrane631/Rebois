import { Component, OnInit } from '@angular/core';
import { AuthService } from '../auth/auth.service';
import { ForetService } from '../services/foret.service';
import { RisqueService } from '../services/risque.service';
import { Indice, NouveauReleve, Secteur } from '../models/models';
import { messageErreur } from '../partage/erreur';

@Component({ selector: 'app-risque', templateUrl: './risque.component.html' })
export class RisqueComponent implements OnInit {
  indices: Indice[] = [];
  secteurs: Secteur[] = [];
  releve: NouveauReleve = { secteurId: 1, temperature: 30, humidite: 40, vent: 20, joursSansPluie: 5 };
  erreur = '';
  succes = '';

  constructor(public auth: AuthService, private service: RisqueService, private foret: ForetService) { }

  ngOnInit(): void {
    this.charger();
    this.foret.secteurs().subscribe(l => { this.secteurs = l; if (l.length) { this.releve.secteurId = l[0].id; } });
  }

  charger(): void {
    this.service.carte().subscribe({ next: l => this.indices = l, error: e => this.erreur = messageErreur(e) });
  }

  ajouter(): void {
    this.erreur = this.succes = '';
    this.service.ajouterReleve(this.releve).subscribe({
      next: () => { this.succes = 'Relevé enregistré, indice recalculé.'; this.charger(); },
      error: e => this.erreur = messageErreur(e)
    });
  }

  nomSecteur(id: number): string {
    return this.secteurs.find(s => s.id === id)?.nom ?? `Secteur ${id}`;
  }
}
