import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Candidature, Statistiques, Statut } from '../models/candidature.model';

/**
 * Ce service s'occupe de TOUS les appels HTTP vers le backend Spring Boot.
 * Les composants n'appellent jamais HttpClient directement : ils passent par ici.
 * (@Injectable providedIn root = une seule instance partagée dans toute l'appli)
 */
@Injectable({ providedIn: 'root' })
export class CandidatureService {

  private readonly url = 'http://localhost:8080/api/candidatures';

  constructor(private http: HttpClient) {}

  // Un Observable = une promesse "améliorée" : il faut faire .subscribe() pour lancer l'appel
  lister(): Observable<Candidature[]> {
    return this.http.get<Candidature[]>(this.url);
  }

  rechercher(texte: string): Observable<Candidature[]> {
    return this.http.get<Candidature[]>(this.url, { params: { recherche: texte } });
  }

  creer(c: Candidature): Observable<Candidature> {
    return this.http.post<Candidature>(this.url, c);
  }

  modifier(id: number, c: Candidature): Observable<Candidature> {
    return this.http.put<Candidature>(`${this.url}/${id}`, c);
  }

  changerStatut(id: number, statut: Statut): Observable<Candidature> {
    return this.http.patch<Candidature>(`${this.url}/${id}/statut`, { statut });
  }

  supprimer(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }

  stats(): Observable<Statistiques> {
    return this.http.get<Statistiques>(`${this.url}/stats`);
  }

  aRelancer(): Observable<Candidature[]> {
    return this.http.get<Candidature[]>(`${this.url}/a-relancer`);
  }
}
