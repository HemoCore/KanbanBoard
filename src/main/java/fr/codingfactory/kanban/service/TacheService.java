package fr.codingfactory.kanban.service;

import fr.codingfactory.kanban.exception.TacheIntrouvableException;
import fr.codingfactory.kanban.model.Priorite;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.model.Utilisateur;
import fr.codingfactory.kanban.repository.TacheRepository;

import fr.codingfactory.kanban.service.tri.StrategieTri;
import fr.codingfactory.kanban.service.tri.TriParPriorite;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class TacheService {

    private final TacheRepository taches;
    private final UtilisateurService utilisateurs;
    private final Clock clock;

    public TacheService(TacheRepository taches, UtilisateurService utilisateurs, Clock clock) {
        this.taches = taches;
        this.utilisateurs = utilisateurs;
        this.clock = clock;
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

    public Tache changerStatut(Long id, Statut nouveau) {
        Tache t = trouver(id);
        t.changerStatut(nouveau);
        return taches.save(t);
    }

    public Tache assigner(Long id, Long utilisateurId) {
        Tache t = trouver(id);
        Utilisateur u = utilisateurs.trouver(utilisateurId);
        t.assigner(u);
        return taches.save(t);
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
