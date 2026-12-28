import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Unite, Utilisateur } from '../models/models';

@Injectable({ providedIn: 'root' })
export class UserService {
  private url = environment.apiUrl;
  constructor(private http: HttpClient) { }

  monProfil(): Observable<Utilisateur> {
    return this.http.get<Utilisateur>(`${this.url}/users/me`);
  }
  creerProfil(p: { nom: string; email: string; gouvernorats: string[] }): Observable<Utilisateur> {
    return this.http.post<Utilisateur>(`${this.url}/users/me`, p);
  }
  lister(): Observable<Utilisateur[]> {
    return this.http.get<Utilisateur[]>(`${this.url}/users`);
  }
  creerUnite(u: Unite): Observable<Unite> {
    return this.http.post<Unite>(`${this.url}/unites`, u);
  }
}
