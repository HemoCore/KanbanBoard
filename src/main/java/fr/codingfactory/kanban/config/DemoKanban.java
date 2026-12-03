package fr.codingfactory.kanban.config;

import fr.codingfactory.kanban.exception.KanbanException;
import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Projet;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.model.Utilisateur;
import fr.codingfactory.kanban.service.CommentaireService;
import fr.codingfactory.kanban.service.ProjetService;
import fr.codingfactory.kanban.service.Statistiques;
import fr.codingfactory.kanban.service.TacheService;
import fr.codingfactory.kanban.service.UtilisateurService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Scénario de démonstration, exécuté une fois après le démarrage.
 * C'est le "main" de notre application console.
 */
@Component
public class DemoKanban implements CommandLineRunner {

    private final TacheService tacheService;
    private final UtilisateurService utilisateurService;
    private final ProjetService projetService;
    private final CommentaireService commentaireService;

    public DemoKanban(TacheService tacheService, UtilisateurService utilisateurService,
                      ProjetService projetService, CommentaireService commentaireService) {
        this.tacheService = tacheService;
        this.utilisateurService = utilisateurService;
        this.projetService = projetService;
        this.commentaireService = commentaireService;
    }

    @Override
    public void run(String... args) {
        System.out.println();
        System.out.println("=== Au démarrage : " + tacheService.compter() + " tâche(s) enregistrée(s) ===");

        if (utilisateurService.compter() == 0) {
            creerDonneesDeDemo();
        }

        System.out.println("\n--- Toutes les tâches ---");
        tacheService.lister().forEach(System.out::println);

        System.out.println("\n--- Tâches EN_COURS ---");
        tacheService.parStatut(Statut.EN_COURS).forEach(System.out::println);

        System.out.println("\n--- Une transition interdite ---");
        Tache derniere = tacheService.lister().get(tacheService.lister().size() - 1);
        try {
            tacheService.changerStatut(derniere.getId(), Statut.TERMINEE);
        } catch (KanbanException e) {
            System.out.println("Refusé : " + e.getMessage());
        }

        System.out.println("\n--- Statistiques ---");
        Statistiques stats = tacheService.statistiques();
        System.out.println("Par statut      : " + stats.nombreParStatutComplet());
        System.out.println("Avancement      : " + Math.round(stats.tauxAvancement()) + " %");
        System.out.println(stats.resumeParUtilisateur());
        System.out.println();

        Utilisateur alice = utilisateurService.trouverParEmail("alice@kanban.fr");

        System.out.println("\n--- Tâches d'Alice (utilisateur "
                + alice.getId() + ") ---");

        tacheService.assigneesA(alice.getId())
                .forEach(System.out::println);

        System.out.println("\n--- Recherche : priorité CRITIQUE et mot « base » ---");

        tacheService.rechercher(null, Priorite.CRITIQUE, null, "base", null)
                .forEach(System.out::println);

        System.out.println("\n--- Recherche : étiquette « ux » ---");

        tacheService.rechercher(null, null, null, null, "ux")
                .forEach(System.out::println);

        System.out.println("\n--- Recherche sans critères ---");
        tacheService.rechercher(null, null, null, null, null)
                .forEach(System.out::println);

        System.out.println("\n--- Recherche : mot « BASE » ---");
        tacheService.rechercher(null, null, null, "BASE", null)
                .forEach(System.out::println);

        System.out.println("\n--- Recherche : étiquette « UX » ---");
        tacheService.rechercher(null, null, null, null, "UX")
                .forEach(System.out::println);

        demoProjets();
        demoCommentaires();
        demoLimiteEnCours();

        /*System.out.println("\n--- Test de persistance du statut ---");

        tacheService.parStatut(Statut.A_FAIRE)
                .stream()
                .findFirst()
                .ifPresent(tache -> {
                    tacheService.changerStatut(tache.getId(), Statut.EN_COURS);
                    System.out.println(tacheService.trouver(tache.getId()));
                });

         */
    }

    /** US-5 : organiser les tâches en projets. */
    private void demoProjets() {
        System.out.println("\n=== US-5 : Projets ===");
        if (projetService.compter() == 0) {
            System.out.println("Aucun projet : les tâches existantes sont rangées dans « Application Kanban »");
            Projet kanban = projetService.creer("Application Kanban");
            tacheService.lister().forEach(t -> projetService.ajouterTache(kanban.getId(), t.getId()));
        }

        for (Projet p : projetService.lister()) {
            System.out.println("\n--- Tâches du " + p + " ---");
            projetService.tachesDe(p.getId()).forEach(System.out::println);
        }

        System.out.println("\n--- Supprimer un projet supprime ses tâches ---");
        Projet jetable = projetService.creer("Projet jetable");
        Tache brouillon = tacheService.creer("Tâche brouillon", null, Priorite.BASSE, null);
        projetService.ajouterTache(jetable.getId(), brouillon.getId());
        System.out.println("Avant suppression : " + tacheService.compter() + " tâche(s), "
                + projetService.tachesDe(jetable.getId()).size() + " dans " + jetable);
        projetService.supprimer(jetable.getId());
        System.out.println("Après suppression : " + tacheService.compter() + " tâche(s)");
        try {
            tacheService.trouver(brouillon.getId());
        } catch (KanbanException e) {
            System.out.println("Refusé : " + e.getMessage());
        }
    }

    /** US-10 : limiter le nombre de tâches EN_COURS par personne. */
    private void demoLimiteEnCours() {
        int limite = tacheService.getLimiteEnCours();
        System.out.println("\n=== US-10 : Limite de " + limite + " tâche(s) EN_COURS par personne ===");
        Utilisateur bob = utilisateurService.trouverParEmail("bob@kanban.fr");

        List<Tache> temporaires = new ArrayList<>();
        try {
            for (int i = 1; i <= limite + 1; i++) {
                Tache t = tacheService.creer("Tâche WIP " + i, null, Priorite.MOYENNE, null);
                temporaires.add(t);
                tacheService.assigner(t.getId(), bob.getId());
                tacheService.changerStatut(t.getId(), Statut.EN_COURS);
                System.out.println("Bob passe EN_COURS : " + tacheService.trouver(t.getId()));
            }
        } catch (KanbanException e) {
            System.out.println("Refusé : " + e.getMessage());
        } finally {
            temporaires.forEach(t -> tacheService.supprimer(t.getId()));
        }
    }

    /** US-6 : commenter une tâche. */
    private void demoCommentaires() {
        System.out.println("\n=== US-6 : Commentaires ===");
        Utilisateur alice = utilisateurService.trouverParEmail("alice@kanban.fr");
        Utilisateur bob = utilisateurService.trouverParEmail("bob@kanban.fr");
        Tache commentee = tacheService.lister().get(0);

        if (commentaireService.compter() == 0) {
            commentaireService.commenter(commentee.getId(), alice.getId(), "Je peux aider sur le modèle JPA.");
            commentaireService.commenter(commentee.getId(), bob.getId(), "Merci, je te montre les entités demain.");
        }

        System.out.println("\n--- Commentaires de " + commentee + " ---");
        commentaireService.commentairesDe(commentee.getId()).forEach(System.out::println);

        System.out.println("\n--- Supprimer une tâche supprime ses commentaires ---");
        Tache temporaire = tacheService.creer("Tâche temporaire", null, Priorite.BASSE, null);
        commentaireService.commenter(temporaire.getId(), alice.getId(), "Commentaire qui va disparaître");
        System.out.println("Avant suppression : " + commentaireService.compter() + " commentaire(s), dont "
                + commentaireService.compterPour(temporaire.getId()) + " sur " + temporaire);
        tacheService.supprimer(temporaire.getId());
        System.out.println("Après suppression : " + commentaireService.compter() + " commentaire(s), dont "
                + commentaireService.compterPour(temporaire.getId()) + " sur la tâche supprimée");
    }

    private void creerDonneesDeDemo() {
        System.out.println("Base vide : création des données de démonstration");
        Utilisateur alice = utilisateurService.creer("Alice", "alice@kanban.fr");
        Utilisateur bob = utilisateurService.creer("Bob", "bob@kanban.fr");

        LocalDate j = LocalDate.now();
        Tache t1 = tacheService.creer("Maquetter l'écran d'accueil", "Figma",
                Priorite.HAUTE, j.plusDays(2), "ux");
        Tache t2 = tacheService.creer("Créer la base de données", null,
                Priorite.CRITIQUE, j.plusDays(1), "back", "jpa");
        tacheService.creer("Écrire le README", null, Priorite.BASSE, null, "doc");

        tacheService.assigner(t1.getId(), alice.getId());
        tacheService.assigner(t2.getId(), bob.getId());
        tacheService.changerStatut(t2.getId(), Statut.EN_COURS);
    }
}
