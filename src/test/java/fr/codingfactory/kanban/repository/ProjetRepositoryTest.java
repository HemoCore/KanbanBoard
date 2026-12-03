package fr.codingfactory.kanban.repository;

import fr.codingfactory.kanban.model.Projet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ProjetRepositoryTest {

    @Autowired
    private ProjetRepository projets;

    private Projet kanban;

    @BeforeEach
    void preparerDonnees() {
        kanban = projets.save(new Projet("Application Kanban"));

        projets.save(new Projet("Site web"));

        projets.flush();
    }

    @Test
    void verifierNomSansTenirCompteDeLaCasse() {
        assertThat(projets.existsByNomIgnoreCase(
                "APPLICATION KANBAN"))
                .isTrue();
    }

    @Test
    void verifierNomInexistant() {
        assertThat(projets.existsByNomIgnoreCase(
                "Projet inconnu"))
                .isFalse();
    }

    @Test
    void trouverProjetSansTenirCompteDeLaCasse() {
        Optional<Projet> resultat =
                projets.findByNomIgnoreCase("APPLICATION KANBAN");

        assertThat(resultat)
                .isPresent()
                .get()
                .extracting(Projet::getId)
                .isEqualTo(kanban.getId());
    }

    @Test
    void rechercherProjetInexistant() {
        Optional<Projet> resultat =
                projets.findByNomIgnoreCase("Projet inconnu");

        assertThat(resultat).isEmpty();
    }
}