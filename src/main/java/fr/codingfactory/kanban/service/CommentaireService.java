package fr.codingfactory.kanban.service;

import fr.codingfactory.kanban.model.Commentaire;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.model.Utilisateur;
import fr.codingfactory.kanban.repository.CommentaireRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentaireService {

    private final CommentaireRepository commentaires;
    private final TacheService tacheService;
    private final UtilisateurService utilisateurService;

    public CommentaireService(CommentaireRepository commentaires, TacheService tacheService,
                              UtilisateurService utilisateurService) {
        this.commentaires = commentaires;
        this.tacheService = tacheService;
        this.utilisateurService = utilisateurService;
    }

    public Commentaire commenter(Long tacheId, Long auteurId, String texte) {
        Tache tache = tacheService.trouver(tacheId);
        Utilisateur auteur = utilisateurService.trouver(auteurId);
        return commentaires.save(new Commentaire(tache, auteur, texte));
    }

    public List<Commentaire> commentairesDe(Long tacheId) {
        tacheService.trouver(tacheId);
        return commentaires.findByTacheIdOrderByDateAsc(tacheId);
    }

    public long compterPour(Long tacheId) {
        return commentaires.countByTacheId(tacheId);
    }

    public long compter() {
        return commentaires.count();
    }
}
