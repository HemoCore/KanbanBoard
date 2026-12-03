package fr.codingfactory.kanban.exception;

public class ProjetIntrouvableException extends KanbanException {
    public ProjetIntrouvableException(Long id) {
        super("Projet #" + id + " introuvable");
    }
    public ProjetIntrouvableException(String nom) {
        super("Projet introuvable avec le nom : " + nom);
    }
}
