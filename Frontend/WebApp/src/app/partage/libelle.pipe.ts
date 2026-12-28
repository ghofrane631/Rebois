import { Pipe, PipeTransform } from '@angular/core';

const LIBELLES: Record<string, string> = {
  CAMION_CITERNE: 'Camion-citerne', EQUIPE_AU_SOL: 'Équipe au sol', HELICOPTERE: 'Hélicoptère',
  RESERVEE: 'Réservé', EN_MAINTENANCE: 'En maintenance', LIBEREE: 'Libérée',
  FUMEE: 'Fumée', SIGNALE: 'Signalé', SECTEUR_A_VERIFIER: 'Secteur à vérifier', CONFIRME: 'Confirmé',
  MOYENS_A_AFFECTER: 'Moyens à affecter', MAITRISE: 'Maîtrisé',
  MODERE: 'Modéré', ELEVE: 'Élevé', TRES_ELEVE: 'Très élevé', EXTREME: 'Extrême',
  BRULE: 'Brûlé', A_EVALUER: 'À évaluer', EVALUEE: 'Évaluée', RESTAUREE: 'Restaurée',
  DEGRADE: 'Dégradé', FORTEMENT_DEGRADE: 'Fortement dégradé', BENEVOLE: 'Bénévole', SYSTEME: 'Système'
};

/** Affiche un code Java de façon lisible : CAMION_CITERNE -> Camion-citerne. */
@Pipe({ name: 'libelle' })
export class LibellePipe implements PipeTransform {
  transform(code?: string | null): string {
    if (!code) { return '—'; }
    const texte = code.replace(/_/g, ' ').toLowerCase();
    return LIBELLES[code] ?? texte.charAt(0).toUpperCase() + texte.slice(1);
  }
}
