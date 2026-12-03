package fr.codingfactory.kanban.exception;

import fr.codingfactory.kanban.model.Utilisateur;

public class LimiteEnCoursAtteinteException extends KanbanException {
    public LimiteEnCoursAtteinteException(Utilisateur utilisateur, int limite) {
        super(utilisateur.getNom() + " a déjà " + limite + " tâche(s) EN_COURS (limite atteinte)");
    }
}
