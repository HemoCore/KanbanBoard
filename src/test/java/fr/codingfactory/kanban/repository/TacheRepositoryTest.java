package fr.codingfactory.kanban.repository;

import fr.codingfactory.kanban.model.*;
import fr.codingfactory.kanban.service.tri.TriParPriorite;
import fr.codingfactory.kanban.service.tri.TriParTitre;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class TacheRepositoryTest {

    @Autowired
    private TacheRepository taches;

    @Autowired
    private UtilisateurRepository utilisateurs;

    @Autowired
    private ProjetRepository projets;

    private Utilisateur alice;
    private Utilisateur bob;

    @BeforeEach
    void preparerDonnees() {

        alice = utilisateurs.save(
                new Utilisateur("Alice", "alice@kanban.fr"));

        bob = utilisateurs.save(
                new Utilisateur("Bob", "bob@kanban.fr"));

        Tache t1 = new Tache("Créer la base", null,
                Priorite.CRITIQUE, null);

        Tache t2 = new Tache("Maquetter l'écran", null,
                Priorite.HAUTE, null);

        Tache t3 = new Tache("Écrire le README", null,
                Priorite.BASSE, null);

        Tache t4 = new Tache("Tester la base", null,
                Priorite.HAUTE, null);

        t1.assigner(bob);
        t2.assigner(alice);
        t4.assigner(alice);

        t1.changerStatut(Statut.EN_COURS);
        t4.changerStatut(Statut.EN_COURS);

        t1.ajouterEtiquette("jpa");
        t1.ajouterEtiquette("back");
        t2.ajouterEtiquette("ux");
        t3.ajouterEtiquette("doc");
        t4.ajouterEtiquette("jpa");

        taches.saveAllAndFlush(List.of(t1, t2, t3, t4));
    }


    // Requêtes dérivées


    @Test
    void trouverTachesParStatut() {
        List<Tache> resultat =
                taches.findByStatut(Statut.EN_COURS);

        assertThat(resultat)
                .extracting(Tache::getTitre)
                .containsExactlyInAnyOrder(
                        "Créer la base",
                        "Tester la base");
    }

    @Test
    void trouverTachesParUtilisateur() {
        List<Tache> resultat =
                taches.findByAssigneId(alice.getId());

        assertThat(resultat)
                .extracting(Tache::getTitre)
                .containsExactlyInAnyOrder(
                        "Maquetter l'écran",
                        "Tester la base");
    }

    @Test
    void rechercherTitreSansTenirCompteDeLaCasse() {
        List<Tache> resultat =
                taches.findByTitreContainingIgnoreCase("BASE");

        assertThat(resultat)
                .extracting(Tache::getTitre)
                .containsExactlyInAnyOrder(
                        "Créer la base",
                        "Tester la base");
    }

    @Test
    void compterTachesParStatut() {
        assertThat(taches.countByStatut(Statut.EN_COURS))
                .isEqualTo(2L);

        assertThat(taches.countByStatut(Statut.A_FAIRE))
                .isEqualTo(2L);

        assertThat(taches.countByStatut(Statut.TERMINEE))
                .isZero();
    }

    @Test
    void trouverTachesParProjet() {
        // Arrange
        Projet kanban = projets.save(
                new Projet("Application Kanban"));

        Projet site = projets.save(
                new Projet("Site web"));

        Tache t1 = new Tache("Créer le menu", null,
                Priorite.HAUTE, null);

        Tache t2 = new Tache("Créer les services", null,
                Priorite.HAUTE, null);

        Tache t3 = new Tache("Créer la page d'accueil", null,
                Priorite.MOYENNE, null);

        kanban.ajouterTache(t1);
        kanban.ajouterTache(t2);
        site.ajouterTache(t3);

        taches.saveAllAndFlush(List.of(t1, t2, t3));

        // Act
        List<Tache> resultat =
                taches.findByProjetId(kanban.getId());

        // Assert
        assertThat(resultat)
                .extracting(Tache::getTitre)
                .containsExactlyInAnyOrder(
                        "Créer le menu",
                        "Créer les services");
    }


    // US-4 : Recherche multicritère JPQL


    @Test
    void rechercherSansCriteres() {
        List<Tache> resultat =
                taches.rechercher(null, null, null, null, null);

        assertThat(resultat)
                .extracting(Tache::getTitre)
                .containsExactlyInAnyOrder(
                        "Créer la base",
                        "Maquetter l'écran",
                        "Écrire le README",
                        "Tester la base");
    }

    @Test
    void rechercherParStatut() {
        List<Tache> resultat =
                taches.rechercher(
                        Statut.EN_COURS, null, null, null, null);

        assertThat(resultat)
                .extracting(Tache::getTitre)
                .containsExactlyInAnyOrder(
                        "Créer la base",
                        "Tester la base");
    }

    @Test
    void rechercherParPriorite() {
        List<Tache> resultat =
                taches.rechercher(
                        null, Priorite.HAUTE, null, null, null);

        assertThat(resultat)
                .extracting(Tache::getTitre)
                .containsExactlyInAnyOrder(
                        "Maquetter l'écran",
                        "Tester la base");
    }

    @Test
    void rechercherParUtilisateur() {
        List<Tache> resultat =
                taches.rechercher(
                        null, null, alice.getId(), null, null);

        assertThat(resultat)
                .extracting(Tache::getTitre)
                .containsExactlyInAnyOrder(
                        "Maquetter l'écran",
                        "Tester la base");
    }

    @Test
    void rechercherParMotSansTenirCompteDeLaCasse() {
        List<Tache> resultat =
                taches.rechercher(null, null, null, "BASE", null);

        assertThat(resultat)
                .extracting(Tache::getTitre)
                .containsExactlyInAnyOrder(
                        "Créer la base",
                        "Tester la base");
    }

    @Test
    void rechercherParEtiquette() {
        List<Tache> resultat =
                taches.rechercher(null, null, null, null, "jpa");

        assertThat(resultat)
                .extracting(Tache::getTitre)
                .containsExactlyInAnyOrder(
                        "Créer la base",
                        "Tester la base");
    }

    @Test
    void rechercherAvecPlusieursCriteres() {
        List<Tache> resultat = taches.rechercher(
                Statut.EN_COURS,
                Priorite.HAUTE,
                alice.getId(),
                "BASE",
                "jpa");

        assertThat(resultat)
                .extracting(Tache::getTitre)
                .containsExactly("Tester la base");
    }

    @Test
    void rechercherSansResultat() {
        List<Tache> resultat = taches.rechercher(
                Statut.EN_COURS,
                Priorite.BASSE,
                null,
                null,
                null);

        assertThat(resultat).isEmpty();
    }

    @Test
    void calculerChargeParUtilisateur() {
        List<ChargeUtilisateur> resultat =
                taches.chargeParUtilisateur(Statut.TERMINEE);

        assertThat(resultat)
                .containsExactly(
                        new ChargeUtilisateur(alice.getId(), "Alice", 2L),
                        new ChargeUtilisateur(bob.getId(), "Bob", 1L));
    }

    @Test
    void exclureTachesTermineesDeLaCharge() {
        // Arrange
        Tache terminee = new Tache("Tâche terminée", null,
                Priorite.HAUTE, null);

        terminee.assigner(alice);
        terminee.changerStatut(Statut.EN_COURS);
        terminee.changerStatut(Statut.TERMINEE);

        taches.saveAndFlush(terminee);

        // Act
        List<ChargeUtilisateur> resultat =
                taches.chargeParUtilisateur(Statut.TERMINEE);

        // Assert
        assertThat(resultat)
                .containsExactly(
                        new ChargeUtilisateur(alice.getId(), "Alice", 2L),
                        new ChargeUtilisateur(bob.getId(), "Bob", 1L));
    }

    @Test
    void trouverTachesEnRetard() {
        // Arrange
        LocalDate date = LocalDate.of(2026, 12, 4);

        Tache ancienne = new Tache("Retard ancien", null,
                Priorite.HAUTE, date.minusDays(3));

        Tache recente = new Tache("Retard récent", null,
                Priorite.HAUTE, date.minusDays(1));

        Tache duJour = new Tache("Échéance du jour", null,
                Priorite.HAUTE, date);

        Tache future = new Tache("Tâche future", null,
                Priorite.HAUTE, date.plusDays(1));

        Tache terminee = new Tache("Tâche terminée", null,
                Priorite.HAUTE, date.minusDays(2));

        recente.changerStatut(Statut.EN_COURS);

        terminee.changerStatut(Statut.EN_COURS);
        terminee.changerStatut(Statut.TERMINEE);

        taches.saveAllAndFlush(List.of(
                recente, ancienne, duJour, future, terminee));

        // Act
        List<Tache> resultat =
                taches.enRetard(date, Statut.TERMINEE);

        // Assert
        assertThat(resultat)
                .extracting(Tache::getTitre)
                .containsExactly(
                        "Retard ancien",
                        "Retard récent");
    }

    @Test
    void trierParPriorite() {
        // Arrange
        LocalDate date = LocalDate.of(2026, 12, 4);

        Tache t5 = new Tache("Configurer Maven", null,
                Priorite.HAUTE, date);

        Tache t6 = new Tache("Configurer Git", null,
                Priorite.HAUTE, date);

        Tache t7 = new Tache("Créer les services", null,
                Priorite.HAUTE, date.minusDays(1));

        Tache t8 = new Tache("Créer le menu", null,
                Priorite.MOYENNE, date);

        taches.saveAllAndFlush(List.of(t5, t6, t7, t8));

        // Act
        List<Tache> resultat =
                taches.findAll(new TriParPriorite().obtenirTri());

        // Assert
        assertThat(resultat)
                .extracting(Tache::getTitre)
                .containsExactly(
                        "Créer la base",
                        "Créer les services",
                        "Configurer Maven",
                        "Configurer Git",
                        "Maquetter l'écran",
                        "Tester la base",
                        "Créer le menu",
                        "Écrire le README");
    }

    @Test
    void paginerTachesParTitre() {
        // Arrange
        PageRequest pageable = PageRequest.of(
                0, 2, new TriParTitre().obtenirTri());

        // Act
        Page<Tache> page1 = taches.findAll(pageable);
        Page<Tache> page2 = taches.findAll(page1.nextPageable());

        // Assert
        assertThat(page1.getTotalElements()).isEqualTo(4L);
        assertThat(page1.getTotalPages()).isEqualTo(2);

        assertThat(page1.getContent())
                .extracting(Tache::getTitre)
                .containsExactly(
                        "Créer la base",
                        "Maquetter l'écran");

        assertThat(page2.getContent())
                .extracting(Tache::getTitre)
                .containsExactly(
                        "Tester la base",
                        "Écrire le README");

        assertThat(page1.hasNext()).isTrue();
        assertThat(page2.hasNext()).isFalse();
    }
}