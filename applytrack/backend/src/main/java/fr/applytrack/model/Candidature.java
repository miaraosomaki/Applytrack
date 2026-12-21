package fr.applytrack.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Une candidature = une ligne dans la table "candidature" de PostgreSQL.
 * @Entity dit à Hibernate : "cette classe correspond à une table".
 */
@Entity
@Table(name = "candidature")
public class Candidature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // PostgreSQL gère l'auto-incrément
    private Long id;

    @NotBlank(message = "Le nom de l'entreprise est obligatoire")
    @Size(max = 100)
    private String entreprise;

    @NotBlank(message = "Le poste est obligatoire")
    @Size(max = 100)
    private String poste;

    // EnumType.STRING = on stocke "ENVOYEE" et pas 1 en base.
    // (Avec ORDINAL, si je change l'ordre de l'enum tout casse, j'ai appris ça à mes dépens)
    @NotNull
    @Enumerated(EnumType.STRING)
    private Statut statut = Statut.A_POSTULER;

    private String lienOffre;

    @Size(max = 100)
    private String contact; // nom du recruteur par ex.

    @Column(length = 1000)
    private String notes;

    private LocalDate dateCandidature;

    // Date du dernier changement de statut : sert pour la fonction "à relancer"
    private LocalDate dateDernierChangement = LocalDate.now();

    // JPA exige un constructeur vide
    public Candidature() {
    }

    public Candidature(String entreprise, String poste, Statut statut) {
        this.entreprise = entreprise;
        this.poste = poste;
        this.statut = statut;
    }

    // ---------- Getters / Setters (le classique) ----------

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEntreprise() { return entreprise; }
    public void setEntreprise(String entreprise) { this.entreprise = entreprise; }

    public String getPoste() { return poste; }
    public void setPoste(String poste) { this.poste = poste; }

    public Statut getStatut() { return statut; }
    public void setStatut(Statut statut) { this.statut = statut; }

    public String getLienOffre() { return lienOffre; }
    public void setLienOffre(String lienOffre) { this.lienOffre = lienOffre; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDate getDateCandidature() { return dateCandidature; }
    public void setDateCandidature(LocalDate dateCandidature) { this.dateCandidature = dateCandidature; }

    public LocalDate getDateDernierChangement() { return dateDernierChangement; }
    public void setDateDernierChangement(LocalDate d) { this.dateDernierChangement = d; }
}
