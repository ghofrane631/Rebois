import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { FeuxSecteur, Secteur } from '../models/models';

@Injectable({ providedIn: 'root' })
export class ForetService {
  private url = `${environment.apiUrl}/secteurs`;
  constructor(private http: HttpClient) { }

  secteurs(): Observable<Secteur[]> {
    return this.http.get<Secteur[]>(this.url);
  }
  /** Forêt demande les feux à Signalement (OpenFeign). */
  feux(id: number): Observable<FeuxSecteur> {
    return this.http.get<FeuxSecteur>(`${this.url}/${id}/feux`);
  }
}
