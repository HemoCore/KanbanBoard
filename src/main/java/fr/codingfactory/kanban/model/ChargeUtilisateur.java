package fr.codingfactory.kanban.model;

public record ChargeUtilisateur(
        Long utilisateurId,
        String nom,
        Long nombreTaches) {
}
