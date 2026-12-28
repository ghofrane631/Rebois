import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { NouveauSignalement, Page, Signalement } from '../models/models';

@Injectable({ providedIn: 'root' })
export class SignalementService {
  private url = `${environment.apiUrl}/signalements`;
  constructor(private http: HttpClient) { }

  lister(): Observable<Page<Signalement>> {
    return this.http.get<Page<Signalement>>(this.url);
  }
  signaler(s: NouveauSignalement): Observable<unknown> {
    return this.http.post(this.url, s);
  }
  confirmer(id: string): Observable<Signalement> {
    return this.http.patch<Signalement>(`${this.url}/${id}/confirmer`, { motif: 'Feu confirmé sur place' });
  }
  fausseAlerte(id: string): Observable<Signalement> {
    return this.http.patch<Signalement>(`${this.url}/${id}/fausse-alerte`, { motif: 'Aucun feu sur place' });
  }
}
