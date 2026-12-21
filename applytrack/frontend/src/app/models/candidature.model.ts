// Ce fichier = le miroir TypeScript de ce que renvoie l'API Java.
// Si je change l'entité Candidature côté Spring, je dois penser à changer ça aussi !

// Les mêmes valeurs que l'enum Statut en Java
export type Statut =
  | 'A_POSTULER'
  | 'ENVOYEE'
  | 'RELANCEE'
  | 'ENTRETIEN'
  | 'OFFRE'
  | 'REFUSEE';

export interface Candidature {
  id?: number;                 // le ? = optionnel (pas d'id avant la création)
  entreprise: string;
  poste: string;
  statut: Statut;
  lienOffre?: string;
  contact?: string;
  notes?: string;
  dateCandidature?: string;    // les dates arrivent en texte "2026-12-19"
  dateDernierChangement?: string;
}

export interface Statistiques {
  total: number;
  parStatut: Record<Statut, number>;
  tauxReponse: number;
  aRelancer: number;
}

// Infos d'affichage pour chaque colonne du tableau (libellé, emoji, couleur)
export interface ColonneInfo {
  statut: Statut;
  libelle: string;
  emoji: string;
  couleur: string;
}

// L'ordre de ce tableau = l'ordre des colonnes à l'écran
export const COLONNES: ColonneInfo[] = [
  { statut: 'A_POSTULER', libelle: 'À postuler',  emoji: '📝', couleur: '#a78bfa' },
  { statut: 'ENVOYEE',    libelle: 'Envoyée',     emoji: '📨', couleur: '#60a5fa' },
  { statut: 'RELANCEE',   libelle: 'Relancée',    emoji: '🔔', couleur: '#fbbf24' },
  { statut: 'ENTRETIEN',  libelle: 'Entretien',   emoji: '🎤', couleur: '#34d399' },
  { statut: 'OFFRE',      libelle: 'Offre reçue', emoji: '🎉', couleur: '#f472b6' },
  { statut: 'REFUSEE',    libelle: 'Refusée',     emoji: '💔', couleur: '#9ca3af' }
];
