import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { ZoneSinistree } from '../models/models';

@Injectable({ providedIn: 'root' })
export class RestaurationService {
  private url = `${environment.apiUrl}/restauration`;
  constructor(private http: HttpClient) { }

  zones(): Observable<ZoneSinistree[]> {
    return this.http.get<ZoneSinistree[]>(`${this.url}/zones`);
  }
  evaluer(id: number, e: { arbresPerdus: number; etatSol: string; risqueErosion: boolean; gravite: string }): Observable<ZoneSinistree> {
    return this.http.post<ZoneSinistree>(`${this.url}/zones/${id}/evaluation`, e);
  }
  /** Restauration demande la végétation d'origine à Forêt (OpenFeign). */
  creerPlan(id: number, budgetEstime: number): Observable<ZoneSinistree> {
    const actions = [
      { type: 'NETTOYAGE', description: 'Nettoyage du bois brûlé' },
      { type: 'REBOISEMENT', description: 'Plantation de jeunes arbres' }
    ];
    return this.http.post<ZoneSinistree>(`${this.url}/zones/${id}/plan`, { budgetEstime, actions });
  }
  ajouterSuivi(id: number, couverturePct: number, gardeId: string): Observable<ZoneSinistree> {
    const date = new Date().toISOString().slice(0, 10);
    return this.http.post<ZoneSinistree>(`${this.url}/zones/${id}/suivis`, { date, couverturePct, gardeId });
  }
}
