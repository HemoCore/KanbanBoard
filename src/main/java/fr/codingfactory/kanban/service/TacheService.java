package fr.codingfactory.kanban.service;

import fr.codingfactory.kanban.exception.LimiteEnCoursAtteinteException;
import fr.codingfactory.kanban.exception.TacheIntrouvableException;
import fr.codingfactory.kanban.model.ChangementStatut;
import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.model.Utilisateur;
import fr.codingfactory.kanban.repository.ChangementStatutRepository;
import fr.codingfactory.kanban.repository.TacheRepository;

import org.springframework.beans.factory.annotation.Value;
import fr.codingfactory.kanban.service.tri.StrategieTri;
import fr.codingfactory.kanban.service.tri.TriParPriorite;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class TacheService {

    private final TacheRepository taches;
    private final UtilisateurService utilisateurs;
    private final ChangementStatutRepository changements;
    private final Clock clock;
    private final int limiteEnCours;

    public TacheService(TacheRepository taches, UtilisateurService utilisateurs,
                        ChangementStatutRepository changements, Clock clock,
                        @Value("${kanban.wip.limite-par-personne}") int limiteEnCours) {
        this.taches = taches;
        this.utilisateurs = utilisateurs;
        this.changements = changements;
        this.clock = clock;
        this.limiteEnCours = limiteEnCours;
    }

    public int getLimiteEnCours() {
        return limiteEnCours;
    }

    // Tri naturel, exécuté en base (même ordre que Tache.compareTo)
    public List<Tache> lister() {
        return lister(new TriParPriorite());
    }

    // Tri avec Strategy
    public List<Tache> lister(StrategieTri strategie) {
        return taches.findAll(strategie.obtenirTri());
    }

    // Pagination avec tri facultatif
    public Page<Tache> lister(Pageable pagination) {
        return taches.findAll(pagination);
    }

    public List<Tache> parStatut(Statut statut) {
        return taches.findByStatut(statut).stream().sorted().toList();
    }

    public Tache trouver(Long id) {
        return taches.findById(id).orElseThrow(() -> new TacheIntrouvableException(id));
    }

    public Tache creer(String titre, String description, Priorite priorite, LocalDate echeance,
                       String... etiquettes) {
        Tache t = new Tache(titre, description, priorite, echeance);
        for (String e : etiquettes) {
            t.ajouterEtiquette(e);
        }
        return taches.save(t);
    }

    @Transactional
    public Tache changerStatut(Long id, Statut nouveau) {
        Tache t = trouver(id);
        if (nouveau == Statut.EN_COURS && t.getStatut() != Statut.EN_COURS) {
            verifierLimiteEnCours(t.getAssigne());
        }
        Statut ancien = t.getStatut();
        t.changerStatut(nouveau);
        Tache enregistree = taches.save(t);
        if (ancien != nouveau) {
            changements.save(new ChangementStatut(enregistree, ancien, nouveau, LocalDateTime.now(clock)));
        }
        return enregistree;
    }

    /** US-8 : les changements de statut d'une tâche, du plus ancien au plus récent. */
    public List<ChangementStatut> historique(Long tacheId) {
        trouver(tacheId);
        return changements.findByTacheIdOrderByDateAscIdAsc(tacheId);
    }

    public Tache assigner(Long id, Long utilisateurId) {
        Tache t = trouver(id);
        Utilisateur u = utilisateurs.trouver(utilisateurId);
        if (t.getStatut() == Statut.EN_COURS && !u.equals(t.getAssigne())) {
            verifierLimiteEnCours(u);
        }
        t.assigner(u);
        return taches.save(t);
    }

    /** US-10 : une personne ne peut pas avoir plus de limiteEnCours tâches EN_COURS. */
    private void verifierLimiteEnCours(Utilisateur utilisateur) {
        if (utilisateur == null) {
            return;
        }
        long enCours = taches.countByAssigneIdAndStatut(utilisateur.getId(), Statut.EN_COURS);
        if (enCours >= limiteEnCours) {
            throw new LimiteEnCoursAtteinteException(utilisateur, limiteEnCours);
        }
    }

    public void supprimer(Long id) {
        if (!taches.existsById(id)) {
            throw new TacheIntrouvableException(id);
        }
        taches.deleteById(id);
    }

    public long compter() {
        return taches.count();
    }

    public Statistiques statistiques() {
        return new Statistiques(taches.findAll(), LocalDate.now(clock));
    }

    public List<Tache> assigneesA(Long utilisateurId){
        utilisateurs.trouver(utilisateurId);

        return taches.findByAssigneId(utilisateurId)
                .stream()
                .sorted()
                .toList();

    }

    public List<Tache> rechercher(
            Statut statut,
            Priorite priorite,
            Long assigneId,
            String mot,
            String etiquette) {

        if (mot != null && mot.isBlank()) {
            mot = null;
        }

        if (etiquette != null && etiquette.isBlank()) {
            etiquette = null;
        }

        if (etiquette != null) {
            etiquette = etiquette.toLowerCase(Locale.ROOT);
        }

        return taches.rechercher(statut, priorite, assigneId, mot, etiquette)
                .stream()
                .sorted()
                .toList();
    }
}
