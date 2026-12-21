import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CandidatureService } from './services/candidature.service';
import { COLONNES, Candidature, Statistiques, Statut } from './models/candidature.model';
import { CarteCandidatureComponent } from './components/carte-candidature.component';
import { FormulaireCandidatureComponent } from './components/formulaire-candidature.component';

/**
 * Composant principal : il charge les données, garde l'état de l'écran
 * et distribue le travail aux petits composants (cartes + formulaire).
 */
@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule, CarteCandidatureComponent, FormulaireCandidatureComponent],
  templateUrl: './app.component.html'
})
export class AppComponent implements OnInit {

  colonnes = COLONNES;

  candidatures: Candidature[] = [];
  stats: Statistiques | null = null;

  recherche = '';
  messageErreur = '';

  // État du formulaire modal
  formulaireOuvert = false;
  candidatureEnEdition: Candidature | null = null;

  constructor(private service: CandidatureService) {}

  // ngOnInit s'exécute une fois quand le composant est créé -> on charge les données ici
  ngOnInit(): void {
    this.charger();
  }

  charger(): void {
    // Si une recherche est saisie on filtre côté API, sinon on prend tout
    const appel = this.recherche.trim()
      ? this.service.rechercher(this.recherche.trim())
      : this.service.lister();

    appel.subscribe({
      next: (liste) => {
        this.candidatures = liste;
        this.messageErreur = '';
      },
      error: () => {
        this.messageErreur = "Impossible de joindre le backend. Est-ce que Spring Boot est lancé sur le port 8080 ? 🤔";
      }
    });

    this.service.stats().subscribe({
      next: (s) => (this.stats = s),
      error: () => {} // l'erreur est déjà affichée au-dessus, pas besoin de la doubler
    });
  }

  // Toutes les candidatures d'une colonne
  candidaturesDe(statut: Statut): Candidature[] {
    return this.candidatures.filter(c => c.statut === statut);
  }

  // ---------- Déplacer une carte ----------

  avancer(c: Candidature): void {
    this.deplacer(c, +1);
  }

  reculer(c: Candidature): void {
    this.deplacer(c, -1);
  }

  private deplacer(c: Candidature, sens: number): void {
    const indexActuel = this.colonnes.findIndex(col => col.statut === c.statut);
    const nouvelIndex = indexActuel + sens;

    // On ne sort pas du tableau (sinon undefined)
    if (nouvelIndex < 0 || nouvelIndex >= this.colonnes.length || c.id === undefined) {
      return;
    }
    this.service.changerStatut(c.id, this.colonnes[nouvelIndex].statut)
      .subscribe(() => this.charger());
  }

  // ---------- Formulaire ----------

  ouvrirAjout(): void {
    this.candidatureEnEdition = null;
    this.formulaireOuvert = true;
  }

  ouvrirEdition(c: Candidature): void {
    this.candidatureEnEdition = c;
    this.formulaireOuvert = true;
  }

  fermerFormulaire(): void {
    this.formulaireOuvert = false;
    this.candidatureEnEdition = null;
  }

  sauvegarder(c: Candidature): void {
    // Avec un id -> modification (PUT), sans id -> création (POST)
    const appel = c.id !== undefined
      ? this.service.modifier(c.id, c)
      : this.service.creer(c);

    appel.subscribe({
      next: () => {
        this.fermerFormulaire();
        this.charger();
      },
      error: () => (this.messageErreur = "Oups, l'enregistrement a échoué.")
    });
  }

  supprimer(c: Candidature): void {
    if (c.id === undefined) {
      return;
    }
    // confirm() = la petite boîte de dialogue du navigateur
    if (confirm(`Supprimer la candidature chez ${c.entreprise} ?`)) {
      this.service.supprimer(c.id).subscribe(() => this.charger());
    }
  }
}
