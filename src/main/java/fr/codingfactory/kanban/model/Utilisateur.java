package fr.codingfactory.kanban.model;

import fr.codingfactory.kanban.repository.Identifiable;

public record Utilisateur (Long id, String nom, String email) implements Identifiable<Long> {
    @Override
    public Long getId() {
        return id;
    }

    // Constructeur compact
    public Utilisateur {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom ne peut pas etre vide");
        }

        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Email invalide");
        }
    }

}
