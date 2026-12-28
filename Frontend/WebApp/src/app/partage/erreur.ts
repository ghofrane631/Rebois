import { HttpErrorResponse } from '@angular/common/http';

/** Transforme une erreur du backend en message clair. */
export function messageErreur(e: HttpErrorResponse): string {
  const detail = e.error?.message ?? e.error?.detail ?? '';
  switch (e.status) {
    case 0: case 502: case 504:
      return 'Gateway injoignable : vérifier que le projet est lancé.';
    case 401:
      return 'Erreur 401 : jeton absent ou expiré, se reconnecter.';
    case 403:
      return 'Erreur 403 : votre rôle ne permet pas cette action.';
    case 503:
      return `Erreur 503 : ${detail || 'service indisponible, réessayer dans une minute.'}`;
    default:
      return `Erreur ${e.status} : ${detail || e.statusText}`;
  }
}
