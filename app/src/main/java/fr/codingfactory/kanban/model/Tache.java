package fr.codingfactory.kanban.model;

import fr.codingfactory.kanban.exception.TransitionInvalideException;
import fr.codingfactory.kanban.repository.Identifiable;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public class Tache implements Identifiable<Long>, Comparable<Tache> {

    // Priorité décroissante, puis échéance la plus proche (sans échéance en dernier)
    private static final Comparator<Tache> ORDRE_NATUREL =
            Comparator.comparing(Tache::getPriorite).reversed()
                    .thenComparing(Tache::getEcheance, Comparator.nullsLast(Comparator.naturalOrder()));

    private final Long id;
    private String titre;
    private String description;
    private Statut statut;
    private Priorite priorite;
    private LocalDate echeance;
    private Utilisateur assigne;
    private final Set<String> etiquettes = new LinkedHashSet<>();

    public Tache(Long id, String titre, String description, Priorite priorite, LocalDate echeance) {
        if (titre == null || titre.isBlank()) {
            throw new IllegalArgumentException("Le titre d'une tâche est obligatoire");
        }
        this.id = id;
        this.titre = titre;
        this.description = description;
        this.priorite = Objects.requireNonNull(priorite, "La priorité est obligatoire");
        this.echeance = echeance;
        this.statut = Statut.A_FAIRE;
    }

    public Tache(Long id, String titre, Priorite priorite) {
        this(id, titre, null, priorite, null);
    }


    public void assigner(Utilisateur utilisateur) {
        this.assigne = utilisateur;
    }

    public void changerStatut(Statut nouveauStatut) {
        Objects.requireNonNull(nouveauStatut, "Le statut est obligatoire");

        if (statut == Statut.TERMINEE && nouveauStatut == Statut.A_FAIRE) {
            throw new TransitionInvalideException(statut, nouveauStatut);
        }
        if (statut == Statut.A_FAIRE && nouveauStatut == Statut.TERMINEE) {
            throw new TransitionInvalideException(statut, nouveauStatut);
        }
        this.statut = nouveauStatut;
    }

    public void ajouterEtiquette(String etiquette) {
        if (etiquette == null || etiquette.isBlank()) {
            throw new IllegalArgumentException("Une étiquette ne peut pas être vide");
        }
        etiquettes.add(etiquette);
    }

    public boolean estEnRetard() {
        return echeance != null
                && echeance.isBefore(LocalDate.now())
                && statut != Statut.TERMINEE;
    }


    @Override
    public Long getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public String getDescription() {
        return description;
    }

    public Statut getStatut() {
        return statut;
    }

    public Priorite getPriorite() {
        return priorite;
    }

    public void setPriorite(Priorite priorite) {
        this.priorite = Objects.requireNonNull(priorite, "La priorité est obligatoire");
    }

    public LocalDate getEcheance() {
        return echeance;
    }

    public Utilisateur getAssigne() {
        return assigne;
    }

    public Set<String> getEtiquettes() {
        return Collections.unmodifiableSet(etiquettes);
    }

    // --- equals / hashCode sur l'identifiant uniquement ---

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tache autre)) return false;
        return Objects.equals(id, autre.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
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
