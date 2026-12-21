import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { COLONNES, Candidature } from '../models/candidature.model';

/**
 * Le formulaire (dans une fenêtre modale) pour ajouter OU modifier une candidature.
 * Si on lui donne une candidature en @Input -> mode "modifier", sinon -> mode "ajouter".
 */
@Component({
  selector: 'app-formulaire-candidature',
  standalone: true,
  imports: [CommonModule, FormsModule], // FormsModule pour pouvoir utiliser [(ngModel)]
  templateUrl: './formulaire-candidature.component.html'
})
export class FormulaireCandidatureComponent implements OnInit {

  @Input() candidature: Candidature | null = null;

  @Output() sauvegarder = new EventEmitter<Candidature>();
  @Output() annuler = new EventEmitter<void>();

  colonnes = COLONNES; // pour remplir la liste déroulante des statuts

  // On travaille sur une COPIE, sinon la carte changerait en direct pendant la saisie
  modele: Candidature = { entreprise: '', poste: '', statut: 'A_POSTULER' };

  erreur = '';

  ngOnInit(): void {
    if (this.candidature) {
      this.modele = { ...this.candidature }; // le "..." copie toutes les propriétés
    }
  }

  get titre(): string {
    return this.candidature ? 'Modifier la candidature' : 'Nouvelle candidature';
  }

  valider(): void {
    // Vérification rapide côté front (le backend revérifie de toute façon avec @NotBlank)
    if (!this.modele.entreprise.trim() || !this.modele.poste.trim()) {
      this.erreur = "L'entreprise et le poste sont obligatoires 😉";
      return;
    }
    this.erreur = '';
    this.sauvegarder.emit(this.modele);
  }
}
