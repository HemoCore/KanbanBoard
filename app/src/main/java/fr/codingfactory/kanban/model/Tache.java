package fr.codingfactory.kanban.model;

import java.util.Set;

public class Tache {

    private final Long id;
    private String titre;
    private Priorite priorite;
    private Statut statut;
    private Utilisateur assigne;
    private Set<String> etiquettes;

    public Tache(Long id, String titre, Priorite priorite,
                 Statut statut, Utilisateur assigne,
                 Set<String> etiquettes) {

        this.id = id;
        this.titre = titre;
        this.priorite = priorite;
        this.statut = statut;
        this.assigne = assigne;
        this.etiquettes = etiquettes;
    }

    public Long getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public Priorite getPriorite() {
        return priorite;
    }

    public Statut getStatut() {
        return statut;
    }

    public Utilisateur getAssigne() {
        return assigne;
    }

    public Set<String> getEtiquettes() {
        return etiquettes;
    }

    @Override
    public String toString() {
        return titre;
    }
}