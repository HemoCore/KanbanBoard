package fr.codingfactory.kanban.repository;

import fr.codingfactory.kanban.model.Utilisateur;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UtilisateurRepositoryTest {

    @Autowired
    private UtilisateurRepository utilisateurs;

    private Utilisateur alice;

    @BeforeEach
    void preparerDonnees() {
        alice = utilisateurs.save(
                new Utilisateur("Alice", "alice@kanban.fr"));

        utilisateurs.save(
                new Utilisateur("Bob", "bob@kanban.fr"));

        utilisateurs.flush();
    }

    @Test
    void verifierEmailSansTenirCompteDeLaCasse() {
        assertThat(utilisateurs.existsByEmailIgnoreCase(
                "ALICE@KANBAN.FR"))
                .isTrue();
    }

    @Test
    void verifierEmailInexistant() {
        assertThat(utilisateurs.existsByEmailIgnoreCase(
                "inconnu@kanban.fr"))
                .isFalse();
    }

    @Test
    void trouverUtilisateurSansTenirCompteDeLaCasse() {
        Optional<Utilisateur> resultat =
                utilisateurs.findByEmailIgnoreCase("ALICE@KANBAN.FR");

        assertThat(resultat)
                .isPresent()
                .get()
                .extracting(Utilisateur::getId)
                .isEqualTo(alice.getId());
    }

    @Test
    void rechercherUtilisateurInexistant() {
        Optional<Utilisateur> resultat =
                utilisateurs.findByEmailIgnoreCase("inconnu@kanban.fr");

        assertThat(resultat).isEmpty();
    }
}