import { Injectable } from '@angular/core';
import { HttpEvent, HttpHandler, HttpInterceptor, HttpRequest } from '@angular/common/http';
import { from, Observable, switchMap } from 'rxjs';
import { AuthService } from './auth.service';

/** Ajoute le jeton à chaque demande, comme le bouton Authorize de Swagger. */
@Injectable()
export class JetonInterceptor implements HttpInterceptor {
  constructor(private auth: AuthService) { }

  intercept(demande: HttpRequest<unknown>, suite: HttpHandler): Observable<HttpEvent<unknown>> {
    return from(this.auth.jeton()).pipe(
      switchMap(jeton => suite.handle(demande.clone({ setHeaders: { Authorization: `Bearer ${jeton}` } })))
    );
  }
}
