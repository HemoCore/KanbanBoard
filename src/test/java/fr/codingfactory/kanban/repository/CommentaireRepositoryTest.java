package fr.codingfactory.kanban.repository;

import fr.codingfactory.kanban.model.Commentaire;
import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.model.Utilisateur;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class CommentaireRepositoryTest {

    @Autowired
    private CommentaireRepository commentaires;

    @Autowired
    private TacheRepository taches;

    @Autowired
    private UtilisateurRepository utilisateurs;

    private Tache t1;
    private Tache t2;
    private Tache t3;

    @BeforeEach
    void preparerDonnees() {
        Utilisateur alice = utilisateurs.save(
                new Utilisateur("Alice", "alice@kanban.fr"));

        Utilisateur bob = utilisateurs.save(
                new Utilisateur("Bob", "bob@kanban.fr"));

        t1 = taches.save(new Tache("Créer la base", null,
                Priorite.CRITIQUE, null));

        t2 = taches.save(new Tache("Créer le menu", null,
                Priorite.HAUTE, null));

        t3 = taches.save(new Tache("Écrire le README", null,
                Priorite.BASSE, null));

        Commentaire c1 = new Commentaire(
                t1, alice, "Travail commencé",
                LocalDateTime.of(2026, 12, 3, 9, 0));

        Commentaire c2 = new Commentaire(
                t1, bob, "Travail à vérifier",
                LocalDateTime.of(2026, 12, 3, 10, 0));

        Commentaire c3 = new Commentaire(
                t2, alice, "Menu terminé",
                LocalDateTime.of(2026, 12, 3, 11, 0));

        commentaires.saveAllAndFlush(List.of(c2, c1, c3));
    }

    @Test
    void trouverCommentairesParTache() {
        List<Commentaire> resultat =
                commentaires.findByTacheIdOrderByDateAsc(t1.getId());

        assertThat(resultat)
                .extracting(Commentaire::getTexte)
                .containsExactly(
                        "Travail commencé",
                        "Travail à vérifier");
    }

    @Test
    void rechercherCommentairesTacheSansCommentaire() {
        List<Commentaire> resultat =
                commentaires.findByTacheIdOrderByDateAsc(t3.getId());

        assertThat(resultat).isEmpty();
    }

    @Test
    void compterCommentairesParTache() {
        assertThat(commentaires.countByTacheId(t1.getId()))
                .isEqualTo(2L);

        assertThat(commentaires.countByTacheId(t2.getId()))
                .isEqualTo(1L);
    }

    @Test
    void compterCommentairesTacheSansCommentaire() {
        assertThat(commentaires.countByTacheId(t3.getId()))
                .isZero();
    }
}