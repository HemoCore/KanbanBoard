package fr.codingfactory.kanban.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
public class ChangementStatut {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tache_id", nullable = false)
    private Tache tache;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Statut ancienStatut;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Statut nouveauStatut;

    @Column(nullable = false)
    private LocalDateTime date;

    protected ChangementStatut() {
    }

    public ChangementStatut(Tache tache, Statut ancienStatut, Statut nouveauStatut, LocalDateTime date) {
        if (tache == null) {
            throw new IllegalArgumentException("La tâche est obligatoire");
        }
        if (ancienStatut == null || nouveauStatut == null) {
            throw new IllegalArgumentException("L'ancien et le nouveau statut sont obligatoires");
        }
        if (date == null) {
            throw new IllegalArgumentException("La date est obligatoire");
        }
        this.tache = tache;
        this.ancienStatut = ancienStatut;
        this.nouveauStatut = nouveauStatut;
        this.date = date;
    }

    public Long getId() { return id; }
    public Tache getTache() { return tache; }
    public Statut getAncienStatut() { return ancienStatut; }
    public Statut getNouveauStatut() { return nouveauStatut; }
    public LocalDateTime getDate() { return date; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ChangementStatut autre)) return false;
        return id != null && id.equals(autre.id);
    }

    @Override
    public int hashCode() {
        return ChangementStatut.class.hashCode();
    }

    @Override
    public String toString() {
        return "[" + date.format(FORMAT) + "] " + ancienStatut + " -> " + nouveauStatut;
    }
}