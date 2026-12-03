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
import fr.codingfactory.kanban.service.StatistiquesService;
import fr.codingfactory.kanban.service.TacheService;
import fr.codingfactory.kanban.service.UtilisateurService;
import fr.codingfactory.kanban.service.tri.TriParEcheance;
import fr.codingfactory.kanban.service.tri.TriParStatut;
import fr.codingfactory.kanban.service.tri.TriParTitre;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Scénario de démonstration, exécuté une fois après le démarrage.
 * C'est le "main" de notre application console.
 */
@Component
@Order(1)
public class DemoKanban implements CommandLineRunner {

    private final TacheService tacheService;
    private final UtilisateurService utilisateurService;
    private final ProjetService projetService;
    private final StatistiquesService statistiquesService;
    private final CommentaireService commentaireService;

    /** Échéance commune à deux tâches HAUTE, pour montrer le départage par id dans le tri. */
    private static final LocalDate ECHEANCE_COMMUNE = LocalDate.of(2026, 12, 4);

    public DemoKanban(TacheService tacheService, UtilisateurService utilisateurService,
                      ProjetService projetService, StatistiquesService statistiquesService,
                      CommentaireService commentaireService) {
        this.tacheService = tacheService;
        this.utilisateurService = utilisateurService;
        this.projetService = projetService;
        this.statistiquesService = statistiquesService;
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

        // US-9 : charge par utilisateur en JPQL
        System.out.println("\n--- Charge par utilisateur (JPQL) ---");

        statistiquesService.chargeParUtilisateur().forEach(r ->
                System.out.println(r.nom() + " : " + r.nombreTaches())
        );

        // US-9 : tâches en retard en JPQL
        System.out.println("\n--- Tâches en retard (JPQL) ---");
        statistiquesService.enRetard().forEach(System.out::println);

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
        demoHistorique();
        demoLimiteEnCours();
        demoTris();
        demoPagination();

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

    /** US-8 : historique des changements de statut d'une tâche. */
    private void demoHistorique() {
        System.out.println("\n=== US-8 : Historique des statuts ===");
        Tache t = tacheService.creer("Tâche suivie", null, Priorite.MOYENNE, null);

        tacheService.changerStatut(t.getId(), Statut.EN_COURS);
        tacheService.changerStatut(t.getId(), Statut.EN_REVUE);
        tacheService.changerStatut(t.getId(), Statut.TERMINEE);
        try {
            tacheService.changerStatut(t.getId(), Statut.A_FAIRE);
        } catch (KanbanException e) {
            System.out.println("Refusé : " + e.getMessage() + " (non enregistré dans l'historique)");
        }

        System.out.println("\n--- Historique de " + tacheService.trouver(t.getId()) + " ---");
        tacheService.historique(t.getId()).forEach(System.out::println);

        System.out.println("\n--- Supprimer une tâche supprime son historique ---");
        tacheService.supprimer(t.getId());
        try {
            tacheService.historique(t.getId());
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

    /** US-11 : trier les tâches (tri exécuté en base avec Sort). */
    private void demoTris() {
        System.out.println("\n=== US-11 : Tris ===");

        // 1. Le tri par défaut : lister() utilise TriParPriorite
        afficher("Ordre naturel : priorité décroissante, puis échéance (sans date à la fin), puis id",
                tacheService.lister());

        // 2. Les autres stratégies, choisies par l'appelant
        afficher("Tri par titre (A → Z)",
                tacheService.lister(new TriParTitre()));
        afficher("Tri par échéance (la plus proche d'abord)",
                tacheService.lister(new TriParEcheance()));
        afficher("Tri par statut, puis titre",
                tacheService.lister(new TriParStatut()));
    }

    /** Affiche une liste de tâches avec leur échéance, pour voir les critères de tri. */
    private void afficher(String titre, List<Tache> liste) {
        System.out.println("\n--- " + titre + " ---");
        liste.forEach(t -> System.out.println(t + " échéance=" + t.getEcheance()));
    }

    /** US-11 : paginer les tâches. */
    private void demoPagination() {
        System.out.println("\n=== US-11 : Pagination ===");

        // Première page (numéro 0), 2 tâches par page, triées par titre
        Page<Tache> page = tacheService.lister(
                PageRequest.of(0, 2, new TriParTitre().obtenirTri())
        );

        System.out.println("Nombre total de tâches : " + page.getTotalElements());
        System.out.println("Nombre total de pages : " + page.getTotalPages());

        // On parcourt toutes les pages : nextPageable() garde la taille et le tri
        while (true) {
            System.out.println("\n--- Page " + (page.getNumber() + 1)
                    + " / " + page.getTotalPages() + " ---");
            page.getContent().forEach(System.out::println);

            if (!page.hasNext()) {
                break;
            }
            page = tacheService.lister(page.nextPageable());
        }
    }

    private void creerDonneesDeDemo() {
        System.out.println("Base vide : création des données de démonstration");
        Utilisateur alice = utilisateurService.creer("Alice", "alice@kanban.fr");
        Utilisateur bob = utilisateurService.creer("Bob", "bob@kanban.fr");

        LocalDate j = LocalDate.now();
        Tache t1 = tacheService.creer("Maquetter l'écran d'accueil", "Figma",
                Priorite.HAUTE, ECHEANCE_COMMUNE, "ux");
        Tache t2 = tacheService.creer("Créer la base de données", null,
                Priorite.CRITIQUE, j.plusDays(1), "back", "jpa");
        tacheService.creer("Ecrire le README", null, Priorite.BASSE, null, "doc");
        // Deux tâches HAUTE pour illustrer les critères secondaires du tri :
        // même échéance que t1 (départage par id) et sans échéance (à la fin)
        tacheService.creer("Rédiger les tests unitaires", null,
                Priorite.HAUTE, ECHEANCE_COMMUNE, "test");
        tacheService.creer("Configurer l'intégration continue", null,
                Priorite.HAUTE, null, "ci");

        tacheService.assigner(t1.getId(), alice.getId());
        tacheService.assigner(t2.getId(), bob.getId());
        tacheService.changerStatut(t2.getId(), Statut.EN_COURS);
    }
}
