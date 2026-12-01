package fr.codingfactory.kanban;


import fr.codingfactory.kanban.exception.KanbanException;
import fr.codingfactory.kanban.exception.TacheIntrouvableException;
import fr.codingfactory.kanban.exception.UtilisateurIntrouvableException;
import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Projet;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.model.Utilisateur;
import fr.codingfactory.kanban.repository.InMemoryRepository;
import fr.codingfactory.kanban.repository.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

public class App {


    public static void main(String[] args) {
        // Repositories
        Repository<Utilisateur, Long> repoUtilisateurs = new InMemoryRepository<>(new AtomicLong()::incrementAndGet);
        Repository<Tache, Long> repoTaches = new InMemoryRepository<>(new AtomicLong()::incrementAndGet);
        Repository<Projet, Long> repoProjets = new InMemoryRepository<>(new AtomicLong()::incrementAndGet);

        // Création des utilisateurs
        Utilisateur alice = new Utilisateur(repoUtilisateurs.prochainId(), "Alice", "alice@test.fr");

        Utilisateur bob = new Utilisateur(repoUtilisateurs.prochainId(), "Bob", "bob@test.fr");

        Utilisateur chloe = new Utilisateur(repoUtilisateurs.prochainId(), "Chloé", "chloe@test.fr");

        List<Tache> taches = new ArrayList<>(List.of(
                tache(repoTaches.prochainId(), "Doc", Priorite.BASSE, Statut.A_FAIRE, alice, "doc"),
                tache(repoTaches.prochainId(), "Connexion", Priorite.CRITIQUE, Statut.EN_COURS, bob, "front", "urgent"),
                tache(repoTaches.prochainId(), "Maquette", Priorite.HAUTE, Statut.TERMINEE, alice, "front"),
                tache(repoTaches.prochainId(), "Paiement", Priorite.CRITIQUE, Statut.EN_COURS, alice, "back", "urgent"),
                tache(repoTaches.prochainId(), "Tests", Priorite.MOYENNE, Statut.A_FAIRE, chloe, "back"),
                tache(repoTaches.prochainId(), "Déploiement", Priorite.HAUTE, Statut.A_FAIRE, null, "devops")));

        // Enregistrement dans les repositories
        repoUtilisateurs.save(alice);
        repoUtilisateurs.save(bob);
        repoUtilisateurs.save(chloe);
        taches.forEach(repoTaches::save);

        Projet projet = new Projet(repoProjets.prochainId(), "KanbanBoard");
        taches.forEach(projet::ajouterTache);
        repoProjets.save(projet);

        System.out.println("Utilisateurs : " + repoUtilisateurs.count()
                + " | Taches : " + repoTaches.count()
                + " | Projets : " + repoProjets.count());

        // Question 1
        List<String> titresUrgents = taches.stream().filter(t -> t.getEtiquettes().contains("urgent")).map(Tache::getTitre).sorted().toList();

        System.out.println("Question 1 :");
        System.out.println(titresUrgents);

        // Question 2
        long NBtachesTermine=taches.stream().filter(t->t.getStatut()==Statut.TERMINEE).count();
        System.out.println("Question 2 :");
        System.out.println(NBtachesTermine);

        //Question 3
        Map<Statut, Long> nb = taches.stream().collect(Collectors.groupingBy(Tache::getStatut, Collectors.counting()));
        System.out.println(nb);

        //Question 4
        List<String> toutesEtiquettes = taches.stream().flatMap(t->t.getEtiquettes().stream()).distinct().sorted().toList();
        System.out.println(toutesEtiquettes);

        //Question 5
        Map<Boolean, List<Tache> >partition=taches.stream().collect(Collectors.partitioningBy(t->t.getAssigne()!=null));
        System.out.println("Question 5 :");
        System.out.println("Assignées : " + partition.get(true));
        System.out.println("Non assignées : " + partition.get(false));

        // Partie 3 : exceptions métier
        System.out.println("Partie 3 :");
        try {
            Tache introuvable = repoTaches.findById(99L)
                    .orElseThrow(() -> new TacheIntrouvableException(99L));
            System.out.println(introuvable);
        } catch (TacheIntrouvableException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        try {
            repoTaches.findById(1L)
                    .orElseThrow(() -> new TacheIntrouvableException(1L))
                    .changerStatut(Statut.TERMINEE); // A_FAIRE -> TERMINEE
        } catch (KanbanException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        try {
            repoTaches.findById(3L)
                    .orElseThrow(() -> new TacheIntrouvableException(3L))
                    .changerStatut(Statut.A_FAIRE); // TERMINEE -> A_FAIRE
        } catch (KanbanException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        try {
            Utilisateur inconnu = repoUtilisateurs.findById(42L)
                    .orElseThrow(() -> new UtilisateurIntrouvableException(42L));
            System.out.println(inconnu);
        } catch (UtilisateurIntrouvableException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

    }

    private static Tache tache(Long id, String titre, Priorite priorite, Statut statut,
                               Utilisateur assigne, String... etiquettes) {
        Tache t = new Tache(id, titre, priorite);
        // On passe par les colonnes intermédiaires (A_FAIRE -> TERMINEE est interdit)
        for (Statut s : Statut.values()) {
            if (s.ordinal() > 0 && s.ordinal() <= statut.ordinal()) {
                t.changerStatut(s);
            }
        }
        t.assigner(assigne);
        for (String e : etiquettes) {
            t.ajouterEtiquette(e);
        }
        return t;
    }

}
