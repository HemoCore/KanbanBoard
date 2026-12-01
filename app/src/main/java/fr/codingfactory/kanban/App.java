package fr.codingfactory.kanban;


import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.model.Utilisateur;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class App {


    public static void main(String[] args) {
        // Création des utilisateurs
        Utilisateur alice = new Utilisateur(1L, "Alice", "alice@test.fr");

        Utilisateur bob = new Utilisateur(2L, "Bob", "bob@test.fr");

        Utilisateur chloe = new Utilisateur(3L, "Chloé", "chloe@test.fr");

        List<Tache> taches = new ArrayList<>(List.of(
                new Tache(1L, "Doc", Priorite.BASSE, Statut.A_FAIRE, alice , Set.of("doc")),
                new Tache(2L, "Connexion", Priorite.CRITIQUE, Statut.EN_COURS, bob, Set.of("front", "urgent")),
                new Tache(3L, "Maquette", Priorite.HAUTE,Statut.TERMINEE,alice, Set.of("front" )),
                new Tache(4L, "Paiement", Priorite.CRITIQUE, Statut.EN_COURS, alice, Set.of("back", "urgent")),
                new Tache(5L, "Tests", Priorite.MOYENNE, Statut.A_FAIRE, chloe, Set.of("back")),
                new Tache(6L, "Déploiement", Priorite.HAUTE, Statut.A_FAIRE, null, Set.of("devops"))));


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

    }

}


