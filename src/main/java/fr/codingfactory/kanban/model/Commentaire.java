package fr.codingfactory.kanban.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
public class Commentaire {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "auteur_id", nullable = false)
    private Utilisateur auteur;

    @Column(nullable = false)
    private LocalDateTime date;

    @Column(nullable = false, length = 1000)
    private String texte;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tache_id", nullable = false)
    private Tache tache;

    protected Commentaire() {
    }

    public Commentaire(Tache tache, Utilisateur auteur, String texte, LocalDateTime date) {
        if (tache == null) {
            throw new IllegalArgumentException("La tâche est obligatoire");
        }
        if (auteur == null) {
            throw new IllegalArgumentException("L'auteur est obligatoire");
        }
        if (texte == null || texte.isBlank()) {
            throw new IllegalArgumentException("Le texte du commentaire est obligatoire");
        }
        if (date == null) {
            throw new IllegalArgumentException("La date est obligatoire");
        }
        this.tache = tache;
        this.auteur = auteur;
        this.texte = texte.trim();
        this.date = date;
    }

    public Long getId() { return id; }
    public Utilisateur getAuteur() { return auteur; }
    public LocalDateTime getDate() { return date; }
    public String getTexte() { return texte; }
    public Tache getTache() { return tache; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Commentaire autre)) return false;
        return id != null && id.equals(autre.id);
    }

    @Override
    public int hashCode() {
        return Commentaire.class.hashCode();
    }

    @Override
    public String toString() {
        return "[" + date.format(FORMAT) + "] " + auteur.getNom() + " : " + texte;
    }
}
