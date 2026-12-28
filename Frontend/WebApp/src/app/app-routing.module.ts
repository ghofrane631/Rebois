import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { AccueilComponent } from './accueil/accueil.component';
import { ForetComponent } from './foret/foret.component';
import { SignalementsComponent } from './signalements/signalements.component';
import { RisqueComponent } from './risque/risque.component';
import { IncidentsComponent } from './incidents/incidents.component';
import { RessourcesComponent } from './ressources/ressources.component';
import { RestaurationComponent } from './restauration/restauration.component';
import { UtilisateursComponent } from './utilisateurs/utilisateurs.component';

const routes: Routes = [
  { path: '', component: AccueilComponent },
  { path: 'signalements', component: SignalementsComponent },
  { path: 'incidents', component: IncidentsComponent },
  { path: 'ressources', component: RessourcesComponent },
  { path: 'foret', component: ForetComponent },
  { path: 'risque', component: RisqueComponent },
  { path: 'restauration', component: RestaurationComponent },
  { path: 'utilisateurs', component: UtilisateursComponent },
  { path: '**', redirectTo: '' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
