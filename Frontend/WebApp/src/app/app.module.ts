import { APP_INITIALIZER, NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { FormsModule } from '@angular/forms';
import { HTTP_INTERCEPTORS, provideHttpClient, withInterceptorsFromDi } from '@angular/common/http';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { AuthService } from './auth/auth.service';
import { JetonInterceptor } from './auth/jeton.interceptor';
import { LibellePipe } from './partage/libelle.pipe';
import { HeurePipe } from './partage/heure.pipe';
import { AccueilComponent } from './accueil/accueil.component';
import { ForetComponent } from './foret/foret.component';
import { SignalementsComponent } from './signalements/signalements.component';
import { RisqueComponent } from './risque/risque.component';
import { IncidentsComponent } from './incidents/incidents.component';
import { RessourcesComponent } from './ressources/ressources.component';
import { RestaurationComponent } from './restauration/restauration.component';
import { UtilisateursComponent } from './utilisateurs/utilisateurs.component';

@NgModule({
  declarations: [
    AppComponent,
    LibellePipe,
    HeurePipe,
    AccueilComponent,
    ForetComponent,
    SignalementsComponent,
    RisqueComponent,
    IncidentsComponent,
    RessourcesComponent,
    RestaurationComponent,
    UtilisateursComponent
  ],
  imports: [BrowserModule, FormsModule, AppRoutingModule],
  providers: [
    provideHttpClient(withInterceptorsFromDi()),
    // 1. au démarrage : connexion à Keycloak
    { provide: APP_INITIALIZER, useFactory: (auth: AuthService) => () => auth.demarrer(), deps: [AuthService], multi: true },
    // 2. à chaque demande : ajout du jeton
    { provide: HTTP_INTERCEPTORS, useClass: JetonInterceptor, multi: true }
  ],
  bootstrap: [AppComponent]
})
export class AppModule { }
