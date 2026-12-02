package fr.codingfactory.kanban;

import fr.codingfactory.kanban.exception.KanbanException;
import fr.codingfactory.kanban.exception.TacheIntrouvableException;
import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Projet;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.model.Utilisateur;
import fr.codingfactory.kanban.repository.InMemoryRepository;
import fr.codingfactory.kanban.repository.Repository;
import fr.codingfactory.kanban.service.Statistiques;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

public class DemoTP1 {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM");
    private static final LocalDate AUJOURDHUI = LocalDate.now();

    public static void main(String[] args) {
        // --- Repositories (une seule classe générique pour les trois) ---
        Repository<Utilisateur, Long> repoUtilisateurs = new InMemoryRepository<>(new AtomicLong()::incrementAndGet);
        Repository<Tache, Long> repoTaches = new InMemoryRepository<>(new AtomicLong()::incrementAndGet);
        Repository<Projet, Long> repoProjets = new InMemoryRepository<>(new AtomicLong()::incrementAndGet);

        // --- Jeu de données ---
        Utilisateur alice = repoUtilisateurs.save(new Utilisateur(repoUtilisateurs.prochainId(), "Alice", "alice@test.fr"));
        Utilisateur bob = repoUtilisateurs.save(new Utilisateur(repoUtilisateurs.prochainId(), "Bob", "bob@test.fr"));
        Utilisateur chloe = repoUtilisateurs.save(new Utilisateur(repoUtilisateurs.prochainId(), "Chloe", "chloe@test.fr"));

        // Échéances relatives à aujourd'hui : négatif = dépassée, null = pas d'échéance
        List<Tache> taches = List.of(
                tache(repoTaches.prochainId(), "Corriger la fuite memoire", Priorite.CRITIQUE, Statut.A_FAIRE, alice, -2, "back", "urgent"),
                tache(repoTaches.prochainId(), "Ecrire la page de connexion", Priorite.HAUTE, Statut.A_FAIRE, bob, 2, "front"),
                tache(repoTaches.prochainId(), "Mettre a jour la doc", Priorite.BASSE, Statut.A_FAIRE, null, -5, "doc"),
                tache(repoTaches.prochainId(), "Configurer la CI", Priorite.MOYENNE, Statut.A_FAIRE, null, null, "devops"),
                tache(repoTaches.prochainId(), "API des taches", Priorite.HAUTE, Statut.EN_COURS, chloe, 4, "back"),
                tache(repoTaches.prochainId(), "Integrer le paiement", Priorite.CRITIQUE, Statut.EN_COURS, alice, -1, "back", "urgent"),
                tache(repoTaches.prochainId(), "Maquette du tableau", Priorite.MOYENNE, Statut.EN_COURS, bob, 7, "front", "design"),
                tache(repoTaches.prochainId(), "Revue du module paiement", Priorite.HAUTE, Statut.EN_REVUE, chloe, -3, "back"),
                tache(repoTaches.prochainId(), "Tests du repository", Priorite.MOYENNE, Statut.EN_REVUE, alice, 1, "tests"),
                tache(repoTaches.prochainId(), "Charte graphique", Priorite.BASSE, Statut.TERMINEE, bob, -10, "design"),
                tache(repoTaches.prochainId(), "Modele de donnees", Priorite.HAUTE, Statut.TERMINEE, chloe, -4, "back"),
                tache(repoTaches.prochainId(), "Initialiser le projet Gradle", Priorite.CRITIQUE, Statut.TERMINEE, alice, -8, "devops"));
        taches.forEach(repoTaches::save);

        Projet projet = new Projet(repoProjets.prochainId(), "KanbanBoard");
        repoTaches.findAll().forEach(projet::ajouterTache);
        repoProjets.save(projet);

        // --- 1. Le tableau, colonne par colonne ---
        System.out.println("##### Projet " + projet.getNom() + " #####");
        for (Statut statut : Statut.values()) {
            List<Tache> colonne = repoTaches.findAll(t -> t.getStatut() == statut).stream().sorted().toList();
            System.out.println();
            System.out.println("=== " + statut.getLibelle() + " (" + colonne.size() + ") ===");
            colonne.forEach(t -> System.out.println(ligne(t)));
        }

        // --- 2. Les statistiques ---
        Statistiques stats = new Statistiques(repoTaches.findAll());
        System.out.println();
        System.out.println("##### Statistiques #####");
        System.out.println("Par statut       : " + stats.nombreParStatut());
        System.out.printf("Avancement       : %.1f %%%n", stats.tauxAvancement());
        System.out.println("En retard        : " + titres(stats.enRetard()));
        System.out.println("Charge           : " + stats.chargeParUtilisateur().entrySet().stream()
                .map(e -> e.getKey().nom() + "=" + e.getValue())
                .sorted()
                .collect(Collectors.joining(", ", "{", "}")));
        System.out.println("3 plus urgentes  : " + titres(stats.plusPrioritaires(3)));
        System.out.println("Etiquettes       : " + stats.toutesLesEtiquettes());
        System.out.println("Prochaine echeance : " + stats.prochaineEcheance()
                .map(DemoTP1::ligne)
                .orElse("aucune"));
        System.out.println("Resume par utilisateur :");
        System.out.println(stats.resumeParUtilisateur());

        // --- 3. Recherche d'une tâche inexistante ---
        System.out.println();
        System.out.println("##### Gestion des erreurs #####");
        try {
            repoTaches.findById(99L).orElseThrow(() -> new TacheIntrouvableException(99L));
        } catch (TacheIntrouvableException e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        // --- 4. Transitions interdites ---
        Tache aFaire = taches.get(2);     // A_FAIRE
        Tache terminee = taches.get(9);   // TERMINEE
        try {
            aFaire.changerStatut(Statut.TERMINEE);
        } catch (KanbanException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
        try {
            terminee.changerStatut(Statut.A_FAIRE);
        } catch (KanbanException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    /** Crée une tâche en passant par les colonnes intermédiaires (A_FAIRE -> TERMINEE est interdit). */
    private static Tache tache(Long id, String titre, Priorite priorite, Statut statut,
                               Utilisateur assigne, Integer joursAvantEcheance, String... etiquettes) {
        LocalDate echeance = joursAvantEcheance == null ? null : AUJOURDHUI.plusDays(joursAvantEcheance);
        Tache t = new Tache(id, titre, null, priorite, echeance);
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

    /** Une ligne du tableau : #7 [CRITIQUE] Corriger la fuite mémoire  échéance 01/12  Alice */
    private static String ligne(Tache t) {
        String echeance = t.getEcheance() == null ? "sans echeance" : "echeance " + t.getEcheance().format(FORMAT_DATE);
        String assigne = t.getAssigne() == null ? "non assignee" : t.getAssigne().nom();
        String retard = t.estEnRetard() ? "  EN RETARD" : "";
        return String.format("#%-3d %-10s %-30s %-16s %s%s",
                t.getId(), "[" + t.getPriorite() + "]", t.getTitre(), echeance, assigne, retard);
    }

    private static String titres(List<Tache> liste) {
        return liste.stream()
                .map(t -> "#" + t.getId() + " " + t.getTitre())
                .collect(Collectors.joining(", "));
    }
}
