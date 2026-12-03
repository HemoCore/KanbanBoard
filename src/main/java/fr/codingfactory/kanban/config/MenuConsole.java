package fr.codingfactory.kanban.config;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import fr.codingfactory.kanban.exception.KanbanException;
import fr.codingfactory.kanban.model.ChangementStatut;
import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.service.TacheService;
import fr.codingfactory.kanban.service.UtilisateurService;

@Component 
@Order (2)
@ConditionalOnProperty(name = "kanban.menu.actif", havingValue = "true") 
public class MenuConsole implements CommandLineRunner{
    
    private final TacheService tacheService;
    private final UtilisateurService utilisateurService;
    private final ConfigurableApplicationContext context;
    private final Scanner scanner = new Scanner(System.in);


    public MenuConsole(TacheService tacheService, UtilisateurService utilisateurService,
                       ConfigurableApplicationContext context) {
        this.tacheService = tacheService;
        this.utilisateurService = utilisateurService;
        this.context = context;
    }

    @Override
    public void run(String... args) throws Exception {
        boolean quitter = false;
        while (!quitter) {
            afficherMenu();
            String choix = scanner.nextLine().trim();
            try {
                switch(choix) {
                    case "1" -> listerTaches();
                    case "2" -> creerTache();
                    case "3" -> faireAvancer();
                    case "4" -> rechercher();
                    case "5" -> afficherHistorique();
                    case "6" -> assigner();
                    case "0" -> quitter = true;
                    default -> System.out.println("Choix inconnu : " + choix);
                }
            } catch(KanbanException | IllegalArgumentException | DateTimeParseException e) {
                System.out.println("Refuse : " + e.getMessage());
            }
        }
        System.out.println("Au revoir");
        System.exit(SpringApplication.exit(context));
    }

    private void afficherMenu() {
        System.out.println();
        System.out.println("===== Menu Kanban =====");
        System.out.println("1. Lister les taches");
        System.out.println("2. Creer une tache");
        System.out.println("3. Faire avancer une tache");
        System.out.println("4. Rechercher des taches");
        System.out.println("5. Historique d'une tache");
        System.out.println("6. Assigner une tache");
        System.out.println("0. Quitter");
        System.out.print("Votre choix : ");
    }

    // ---------- Saisie ----------
    private String lireTexte(String question) {
        System.out.print(question + " : ");
        return scanner.nextLine().trim();
    }

    /** Renvoie null si l'utilisateur appuie juste sur Entree. */
    private String lireTexteFacultatif(String question) {
        String texte = lireTexte(question + " (Entree pour passer)");
        return texte.isEmpty() ? null : texte;
    }

    private Long lireLong(String question) {
        return Long.parseLong(lireTexte(question));
    }

    private Long lireLongFacultatif(String question) {
        String texte = lireTexteFacultatif(question);
        return texte == null ? null : Long.parseLong(texte);
    }

    /** Affiche les valeurs possibles, accepte les minuscules. */
    private <E extends Enum<E>> E lireEnum(String question, Class<E> type) {
        String texte = lireTexte(question + " " + Arrays.toString(type.getEnumConstants()));
        return Enum.valueOf(type, texte.toUpperCase());
    }

    private <E extends Enum<E>> E lireEnumFacultatif(String question, Class<E> type) {
        String texte = lireTexteFacultatif(question + " " + Arrays.toString(type.getEnumConstants()));
        return texte == null ? null : Enum.valueOf(type, texte.toUpperCase());
    }

    /** Format attendu : 2026-12-31. */
    private LocalDate lireDateFacultative(String question) {
        String texte = lireTexteFacultatif(question + " (AAAA-MM-JJ)");
        return texte == null ? null : LocalDate.parse(texte);
    }

    /** Etiquettes separees par des virgules : "back, jpa". */
    private String[] lireEtiquettes() {
        String texte = lireTexteFacultatif("Etiquettes (separees par des virgules)");
        if (texte == null) {
            return new String[0];
        }
        return Arrays.stream(texte.split(","))
                .map(String::trim)
                .filter(e -> !e.isEmpty())
                .toArray(String[]::new);
    }

    // ---------- Actions ----------

    private void listerTaches() {
        afficher(tacheService.lister());
    }

    private void creerTache() {
        String titre = lireTexte("Titre");
        String description = lireTexteFacultatif("Description");
        Priorite priorite = lireEnum("Priorite", Priorite.class);
        LocalDate echeance = lireDateFacultative("Echeance");
        String[] etiquettes = lireEtiquettes();

        Tache t = tacheService.creer(titre, description, priorite, echeance, etiquettes);
        System.out.println("Tache creee : " + t);
    }

    private void faireAvancer() {
        Long id = lireLong("Id de la tache");
        System.out.println("Actuellement : " + tacheService.trouver(id));
        Statut nouveau = lireEnum("Nouveau statut", Statut.class);

        Tache t = tacheService.changerStatut(id, nouveau);
        System.out.println("Tache mise a jour : " + t);
    }

    private void rechercher() {
        System.out.println("Tous les criteres sont facultatifs.");
        Statut statut = lireEnumFacultatif("Statut", Statut.class);
        Priorite priorite = lireEnumFacultatif("Priorite", Priorite.class);
        Long assigneId = lireLongFacultatif("Id de la personne assignee");
        String mot = lireTexteFacultatif("Mot du titre");
        String etiquette = lireTexteFacultatif("Etiquette");

        afficher(tacheService.rechercher(statut, priorite, assigneId, mot, etiquette));
    }

    private void assigner() {
        Long id = lireLong("Id de la tache");
        System.out.println("Actuellement : " + tacheService.trouver(id));
        utilisateurService.lister().forEach(u -> System.out.println("  " + u.getId() + ". " + u.getNom()));
        Long utilisateurId = lireLong("Id de la personne");

        Tache t = tacheService.assigner(id, utilisateurId);
        System.out.println("Tache assignee a " + t.getAssigne().getNom() + " : " + t);
    }

    private void afficherHistorique() {
        Long id = lireLong("Id de la tache");
        System.out.println(tacheService.trouver(id));
        List<ChangementStatut> historique = tacheService.historique(id);
        if (historique.isEmpty()) {
            System.out.println("Aucun changement de statut.");
            return;
        }
        historique.forEach(System.out::println);
    }

    private void afficher(List<Tache> taches) {
        if (taches.isEmpty()) {
            System.out.println("Aucune tache.");
            return;
        }
        taches.forEach(System.out::println);
    }
}