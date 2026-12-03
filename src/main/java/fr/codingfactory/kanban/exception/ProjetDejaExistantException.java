package fr.codingfactory.kanban.exception;

public class ProjetDejaExistantException extends KanbanException {
    public ProjetDejaExistantException(String nom) {
        super("Un projet nommé « " + nom + " » existe déjà");
    }
}
