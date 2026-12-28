import { Component, OnInit } from '@angular/core';
import { ForetService } from '../services/foret.service';
import { FeuxSecteur, Secteur } from '../models/models';
import { messageErreur } from '../partage/erreur';

@Component({ selector: 'app-foret', templateUrl: './foret.component.html' })
export class ForetComponent implements OnInit {
  secteurs: Secteur[] = [];
  feux?: FeuxSecteur;
  erreur = '';

  constructor(private service: ForetService) { }

  ngOnInit(): void {
    this.service.secteurs().subscribe({ next: l => this.secteurs = l, error: e => this.erreur = messageErreur(e) });
  }

  voirFeux(s: Secteur): void {
    this.erreur = '';
    this.service.feux(s.id).subscribe({ next: f => this.feux = f, error: e => this.erreur = messageErreur(e) });
  }
}
