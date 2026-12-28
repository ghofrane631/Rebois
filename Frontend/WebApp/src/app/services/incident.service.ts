import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Incident, IncidentDetail, NouveauBilan } from '../models/models';

@Injectable({ providedIn: 'root' })
export class IncidentService {
  private url = `${environment.apiUrl}/incidents`;
  constructor(private http: HttpClient) { }

  lister(): Observable<Incident[]> {
    return this.http.get<Incident[]>(this.url);
  }
  detail(id: number): Observable<IncidentDetail> {
    return this.http.get<IncidentDetail>(`${this.url}/${id}`);
  }
  changerStatut(id: number, statut: string): Observable<Incident> {
    return this.http.patch<Incident>(`${this.url}/${id}/statut`, { statut });
  }
  /** Coordination demande des véhicules à Ressources (OpenFeign). */
  demanderMoyens(id: number, type: string, nombre: number): Observable<unknown> {
    return this.http.post(`${this.url}/${id}/moyens`, { type, nombre });
  }
  /** Clôture : Coordination publie « intervention terminée » dans RabbitMQ. */
  cloturer(id: number, bilan: NouveauBilan): Observable<unknown> {
    return this.http.put(`${this.url}/${id}/bilan`, bilan);
  }
}
