package fr.codingfactory.kanban.model;

import fr.codingfactory.kanban.exception.TransitionInvalideException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import org.hibernate.annotations.Formula;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

@Entity
public class Tache implements Comparable<Tache> {

    private static final Comparator<Tache> ORDRE_NATUREL = Comparator.comparing(Tache::getPriorite).reversed()
            .thenComparing(Tache::getEcheance,
                    Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(Tache::getId,
                    Comparator.nullsLast(Comparator.naturalOrder()));

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; 

    @Column(nullable = false, length = 100)
    private String titre;

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Statut statut = Statut.A_FAIRE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priorite priorite;

    /**
     * Poids de la priorité calculé par la base (CRITIQUE = 4 ... BASSE = 1).
     * Lecture seule : sert uniquement à trier en base selon l'ordre métier,
     * car la colonne priorite est stockée en texte (tri alphabétique sinon).
     */
    @Formula("""
            case priorite
                when 'CRITIQUE' then 4
                when 'HAUTE' then 3
                when 'MOYENNE' then 2
                when 'BASSE' then 1
                else 0
            end
            """)
    private int poidsPriorite;

    private LocalDate echeance;

    @ManyToOne
    @JoinColumn(name = "assigne_id")
    private Utilisateur assigne;

    /** Côté propriétaire de la relation Projet ↔ Tache : porte la colonne projet_id. */
    @ManyToOne
    @JoinColumn(name = "projet_id")
    private Projet projet;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "tache_etiquettes", joinColumns = @JoinColumn(name = "tache_id"))
    @Column(name = "etiquette")
    private Set<String> etiquettes = new HashSet<>();

    /** Côté inverse : supprimer une tâche supprime ses commentaires. */
    @OneToMany(mappedBy = "tache", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<Commentaire> commentaires = new ArrayList<>();

    /** Côté inverse : supprimer une tâche supprime son historique de statuts. */
    @OneToMany(mappedBy = "tache", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<ChangementStatut> historique = new ArrayList<>();

    protected Tache() {
    }

    public Tache(String titre, Priorite priorite) {
        this(titre, "", priorite, null);
    }

    public Tache(String titre, String description,
            Priorite priorite, LocalDate echeance) {
        if (titre == null || titre.isBlank()) {
            throw new IllegalArgumentException("Le titre est obligatoire");
        }
        if (priorite == null) {
            throw new IllegalArgumentException("La priorité est obligatoire");
        }
        this.titre = titre;
        this.description = description;
        this.priorite = priorite;
        this.echeance = echeance;
    }

    public void assigner(Utilisateur utilisateur) {
        this.assigne = utilisateur;
    }

    /** Appelé uniquement par Projet.ajouterTache, qui garde les deux côtés cohérents. */
    void rattacherA(Projet projet) {
        this.projet = projet;
    }

    public void changerStatut(Statut nouveau) {
        if (nouveau == null) {
            throw new IllegalArgumentException("Le statut est obligatoire");
        }
        if (statut == Statut.TERMINEE && nouveau == Statut.A_FAIRE) {
            throw new TransitionInvalideException(statut, nouveau);
        }
        if (statut == Statut.A_FAIRE && nouveau == Statut.TERMINEE) {
            throw new TransitionInvalideException(statut, nouveau);
        }
        this.statut = nouveau;
    }

    public void ajouterEtiquette(String etiquette) {
        if (etiquette == null || etiquette.isBlank()) {
            throw new IllegalArgumentException("Étiquette vide");
        }
        etiquettes.add(etiquette.trim().toLowerCase());
    }

    public boolean estEnRetard(LocalDate aujourdhui) {
        return echeance != null
                && echeance.isBefore(aujourdhui)
                && statut != Statut.TERMINEE;
    }

    public boolean estTerminee() {
        return statut == Statut.TERMINEE;
    }

    public Long getId() { return id; }
    public String getTitre() { return titre; }
    public String getDescription() { return description; }
    public Statut getStatut() { return statut; }
    public Priorite getPriorite() { return priorite; }
    public LocalDate getEcheance() { return echeance; }
    public Utilisateur getAssigne() { return assigne; }
    public Projet getProjet() { return projet; }
    public Set<String> getEtiquettes() { return Collections.unmodifiableSortedSet(new TreeSet<>(etiquettes)); }

    public void setTitre(String titre) {
        if (titre == null || titre.isBlank()) {
            throw new IllegalArgumentException("Le titre est obligatoire");
        }
        this.titre = titre;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPriorite(Priorite priorite) {
        this.priorite = priorite;
    }

    public void setEcheance(LocalDate echeance) {
        this.echeance = echeance;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Tache autre))
            return false;
        return id != null && id.equals(autre.id);
    }

    @Override
    public int hashCode() {
        return Tache.class.hashCode();
    }

    @Override
    public int compareTo(Tache autre) {
        return ORDRE_NATUREL.compare(this, autre);
    }

    @Override
    public String toString() {
        return "#" + id + " [" + priorite + "] " + titre + " (" + statut + ")";
    }
}
