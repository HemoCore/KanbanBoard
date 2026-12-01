package fr.codingfactory.kanban.model;

import fr.codingfactory.kanban.repository.Identifiable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Projet implements Identifiable<Long> {
    private final Long id;
    private String nom;
    private final List<Tache> taches;

    public Projet(Long id, String nom){
        this.id = id;
        this.nom = nom;
        this.taches = new ArrayList<>();
    }

    @Override
    public Long getId() {
        return this.id;
    }

    public String getNom() {
        return nom;
    }

    public void ajouterTache(Tache tache) {
        if (!taches.contains(tache)) {
            taches.add(tache);
        }
    }

    public void retirerTache(Long id) {
        taches.removeIf(t -> t.getId().equals(id));
    }

    public List<Tache> getTaches() {
        return Collections.unmodifiableList(taches);
    }
}
