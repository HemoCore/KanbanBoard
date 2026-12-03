package fr.codingfactory.kanban.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


@Entity
public class Projet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nom;

    @OneToMany(mappedBy = "projet", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<Tache> taches = new ArrayList<>();

    protected Projet() {
    }

    public Projet(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du projet est obligatoire");
        }
        this.nom = nom.trim();
    }

    public void ajouterTache(Tache tache) {
        if (tache == null) {
            throw new IllegalArgumentException("La tâche est obligatoire");
        }
        Projet ancien = tache.getProjet();
        if (ancien != null) {
            ancien.taches.remove(tache);
        }
        taches.add(tache);
        tache.rattacherA(this);
    }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public List<Tache> getTaches() { return Collections.unmodifiableList(taches); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Projet autre)) return false;
        return id != null && id.equals(autre.id);
    }

    @Override
    public int hashCode() {
        return Projet.class.hashCode();
    }

    @Override
    public String toString() {
        return "Projet #" + id + " « " + nom + " »";
    }
}
