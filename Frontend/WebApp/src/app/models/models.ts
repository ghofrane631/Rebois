// Les mêmes champs que les réponses JSON des microservices (visibles dans Swagger).

export type Role = 'GARDE' | 'BENEVOLE' | 'PROTECTION_CIVILE' | 'ADMIN';

// Forêt
export interface Secteur {
  id: number; code: string; nom: string; latitude: number; longitude: number; rayonM: number;
  vegetation: string; etat: string; gouvernorat: string;
}
export interface FeuxSecteur {
  secteurId: number; nom: string; nombreFeux: number;
  feux: { id: string; type: string; intensite: number; description?: string }[];
}

// Signalement
export interface Signalement {
  id: string; secteurId?: number; gouvernorat?: string; type: string; intensite: number;
  description?: string; statut: string; creeLe?: string;
}
export interface NouveauSignalement {
  type: string; latitude: number; longitude: number; intensite: number; description: string;
}
export interface Page<T> { content: T[]; }

// Risque
export interface Indice { secteurId: number; indice: number; niveau: string; feuxRecents: number; majLe?: string; }
export interface NouveauReleve {
  secteurId: number; temperature: number; humidite: number; vent: number; joursSansPluie: number;
}

// Coordination de crise
export interface Incident {
  id: number; signalementId: string; secteurId: number; gouvernorat: string;
  niveauRisque: string; statut: string; ouvertLe: string;
}
export interface IncidentDetail {
  incident: Incident;
  chronologie: { id: number; heure: string; action: string; source: string }[];
  moyens: { id: number; ressourceId: number; type: string; engageLe: string }[];
  bilan?: { surfaceBruleeHa: number; dureeMin: number; cause?: string };
}
export interface NouveauBilan { surfaceBruleeHa: number; dureeMin: number; cause: string; }

// Ressources
export interface NouvelleRessource {
  type: string; uniteId: number; gouvernorat: string; latitude: number; longitude: number;
}
export interface Ressource extends NouvelleRessource { id: number; statut: string; }
export interface NouvelleReservation { incidentId: number; type: string; nombre: number; lat: number; lng: number; }
export interface Reservation {
  id: number; ressourceId: number; type: string; incidentId: number; debut: string; fin?: string; statut: string;
}

// Restauration
export interface ZoneSinistree {
  id: number; incidentId: number; secteurId: number; surfaceBruleeHa: number; gouvernorat: string;
  gravite?: string; statut: string;
  plan?: { vegetationCible?: string; budgetEstime?: number;
           actions: { id: number; type: string; description: string; realisee: boolean }[] };
  suivis: { id: number; date: string; couverturePct: number }[];
}

// User
export interface Utilisateur {
  id: number; nom: string; email: string; role: string; uniteId?: number; gouvernorats: string[];
}
export interface Unite { id?: number; nom: string; gouvernorat: string; type: string; }
