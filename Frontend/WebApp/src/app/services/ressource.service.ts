import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { NouvelleReservation, NouvelleRessource, Reservation, Ressource } from '../models/models';

@Injectable({ providedIn: 'root' })
export class RessourceService {
  private url = `${environment.apiUrl}/ressources`;
  constructor(private http: HttpClient) { }

  lister(): Observable<Ressource[]> {
    return this.http.get<Ressource[]>(this.url);
  }
  /** Ressources demande à User si la caserne existe (OpenFeign) : sinon 404. */
  ajouter(r: NouvelleRessource): Observable<Ressource> {
    return this.http.post<Ressource>(this.url, r);
  }
  changerStatut(id: number, statut: string): Observable<Ressource> {
    return this.http.patch<Ressource>(`${this.url}/${id}/statut`, { statut });
  }
  reserver(r: NouvelleReservation): Observable<unknown> {
    return this.http.post(`${this.url}/reservations`, r);
  }
  reservations(incidentId: number): Observable<Reservation[]> {
    return this.http.get<Reservation[]>(`${this.url}/reservations`, { params: { incidentId } });
  }
  liberer(reservationId: number): Observable<unknown> {
    return this.http.delete(`${this.url}/reservations/${reservationId}`);
  }
}
