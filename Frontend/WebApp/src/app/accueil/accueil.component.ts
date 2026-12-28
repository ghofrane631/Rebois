import { Component, OnInit } from '@angular/core';
import { AuthService } from '../auth/auth.service';
import { ForetService } from '../services/foret.service';
import { IncidentService } from '../services/incident.service';
import { RessourceService } from '../services/ressource.service';
import { SignalementService } from '../services/signalement.service';

@Component({ selector: 'app-accueil', templateUrl: './accueil.component.html', styleUrl: './accueil.component.css' })
export class AccueilComponent implements OnInit {
  feux?: number;
  incidents?: number;
  libres?: number;
  brules?: number;

  constructor(public auth: AuthService, private signalements: SignalementService, private incidentsApi: IncidentService,
              private ressources: RessourceService, private foret: ForetService) { }

  ngOnInit(): void {
    this.signalements.lister().subscribe(p => this.feux = p.content.filter(s => s.statut === 'CONFIRME').length);
    this.ressources.lister().subscribe(l => this.libres = l.filter(r => r.statut === 'DISPONIBLE').length);
    this.foret.secteurs().subscribe(l => this.brules = l.filter(s => s.etat === 'BRULE').length);
    if (this.auth.a('GARDE', 'PROTECTION_CIVILE', 'ADMIN')) {
      this.incidentsApi.lister().subscribe(l => this.incidents = l.filter(i => i.statut !== 'CLOS').length);
    }
  }
}
