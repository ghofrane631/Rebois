import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Indice, NouveauReleve } from '../models/models';

@Injectable({ providedIn: 'root' })
export class RisqueService {
  private url = `${environment.apiUrl}/risque`;
  constructor(private http: HttpClient) { }

  carte(): Observable<Indice[]> {
    return this.http.get<Indice[]>(`${this.url}/carte`);
  }
  ajouterReleve(r: NouveauReleve): Observable<unknown> {
    return this.http.post(`${this.url}/releves`, r);
  }
}
