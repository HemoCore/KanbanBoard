package fr.codingfactory.kanban.service;

import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.model.Utilisateur;

import java.util.*;
import java.util.stream.Collectors;

public class Statistiques {

    private final Collection<Tache> taches;

    public Statistiques(Collection<Tache> taches) {
        this.taches = taches;
    }

    public Map<Statut, Long> nombreParStatut(){
        return taches.stream().collect(Collectors.groupingBy(Tache::getStatut, Collectors.counting()));
    }

    List<Tache> enRetard(){
        return taches.stream().filter(Tache::estEnRetard).sorted(Comparator.comparing(Tache::getEcheance)).toList();
    }

    Map<Utilisateur, Long> chargeParUtilisateur(){

        return taches.stream().filter(t -> t.getAssigne() != null)
                .filter(t -> t.getStatut() != Statut.TERMINEE).collect(Collectors.groupingBy(Tache::getAssigne, Collectors.counting()));
    }

    List<Tache> plusPrioritaires(int n){
        return taches.stream().filter(t -> t.getStatut() != Statut.TERMINEE).sorted().limit(n).toList();
    }

    double tauxAvancement(){
        if (taches.isEmpty()) {
            return 0.0;
        }

        long nombreTerminees = taches.stream()
                .filter(t -> t.getStatut() == Statut.TERMINEE)
                .count();

        return nombreTerminees * 100.0 / taches.size();

    }

    Set<String> toutesLesEtiquettes(){
       return taches.stream()
                .flatMap(t -> t.getEtiquettes().stream())
                .collect(Collectors.toCollection(TreeSet::new));

    }

    Optional<Tache> prochaineEcheance(){
        return taches.stream().filter(t -> t.getStatut() != Statut.TERMINEE).filter(t -> t.getEcheance() != null).min(Comparator.comparing(Tache::getEcheance));
    }

    String resumeParUtilisateur(){
        return taches.stream().filter(t -> t.getAssigne() != null)
                .collect(Collectors.groupingBy(
                        t->t.getAssigne().nom(),Collectors.mapping(
                                Tache::getTitre,
                                Collectors.joining(", "))
                        )). entrySet().stream().map(e -> e.getKey() + " : " + e.getValue()).collect(Collectors.joining("\n"));



    }

}
