package fr.applytrack.model;

/**
 * Les étapes d'une candidature (comme les colonnes d'un tableau Trello).
 * J'ai mis un libellé + un emoji pour que le front n'ait pas à les inventer.
 */
public enum Statut {

    A_POSTULER("À postuler", "📝"),
    ENVOYEE("Envoyée", "📨"),
    RELANCEE("Relancée", "🔔"),
    ENTRETIEN("Entretien", "🎤"),
    OFFRE("Offre reçue", "🎉"),
    REFUSEE("Refusée", "💔");

    private final String libelle;
    private final String emoji;

    // Un constructeur d'enum est toujours privé (vu en cours de POO)
    Statut(String libelle, String emoji) {
        this.libelle = libelle;
        this.emoji = emoji;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getEmoji() {
        return emoji;
    }

    /**
     * Un statut est "final" quand il n'y a plus rien à faire dessus :
     * soit j'ai l'offre, soit c'est refusé.
     */
    public boolean estFinal() {
        return this == OFFRE || this == REFUSEE;
    }

    /**
     * Est-ce que ce statut compte comme "j'ai eu une réponse" ?
     * Utile pour calculer le taux de réponse dans les stats.
     */
    public boolean estUneReponse() {
        return this == ENTRETIEN || this == OFFRE || this == REFUSEE;
    }
}
