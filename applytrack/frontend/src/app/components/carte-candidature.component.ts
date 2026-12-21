import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Candidature } from '../models/candidature.model';

/**
 * Une petite carte = une candidature dans le tableau.
 * C'est un composant "bête" : il affiche et il prévient son parent (AppComponent)
 * quand on clique, mais il ne parle jamais à l'API lui-même.
 * @Input = données qui arrivent du parent / @Output = événements qui remontent au parent.
 */
@Component({
  selector: 'app-carte-candidature',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './carte-candidature.component.html'
})
export class CarteCandidatureComponent {

  @Input({ required: true }) candidature!: Candidature;
  @Input() premiereColonne = false;   // pour cacher le bouton "reculer"
  @Input() derniereColonne = false;   // pour cacher le bouton "avancer"

  @Output() avancer = new EventEmitter<Candidature>();
  @Output() reculer = new EventEmitter<Candidature>();
  @Output() modifier = new EventEmitter<Candidature>();
  @Output() supprimer = new EventEmitter<Candidature>();

  // Nombre de jours depuis le dernier changement de statut
  get joursDepuisChangement(): number {
    if (!this.candidature.dateDernierChangement) {
      return 0;
    }
    const debut = new Date(this.candidature.dateDernierChangement).getTime();
    const maintenant = new Date().getTime();
    // une journée = 1000 ms * 60 s * 60 min * 24 h
    return Math.floor((maintenant - debut) / (1000 * 60 * 60 * 24));
  }

  // Même règle que le backend : envoyée depuis plus de 7 jours = à relancer
  get aRelancer(): boolean {
    return this.candidature.statut === 'ENVOYEE' && this.joursDepuisChangement > 7;
  }
}
