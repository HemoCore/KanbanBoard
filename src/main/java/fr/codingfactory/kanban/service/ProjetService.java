package fr.codingfactory.kanban.service;

import fr.codingfactory.kanban.exception.ProjetDejaExistantException;
import fr.codingfactory.kanban.exception.ProjetIntrouvableException;
import fr.codingfactory.kanban.model.Projet;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.repository.ProjetRepository;
import fr.codingfactory.kanban.repository.TacheRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjetService {

    private final ProjetRepository projets;
    private final TacheRepository taches;
    private final TacheService tacheService;

    public ProjetService(ProjetRepository projets, TacheRepository taches, TacheService tacheService) {
        this.projets = projets;
        this.taches = taches;
        this.tacheService = tacheService;
    }

    public Projet creer(String nom) {
        if (nom != null && projets.existsByNomIgnoreCase(nom.trim())) {
            throw new ProjetDejaExistantException(nom);
        }
        return projets.save(new Projet(nom));
    }

    public List<Projet> lister() {
        return projets.findAll();
    }

    public Projet trouver(Long id) {
        return projets.findById(id).orElseThrow(() -> new ProjetIntrouvableException(id));
    }

    public Projet trouverParNom(String nom) {
        return projets.findByNomIgnoreCase(nom).orElseThrow(() -> new ProjetIntrouvableException(nom));
    }

    public long compter() {
        return projets.count();
    }


    @Transactional
    public Tache ajouterTache(Long projetId, Long tacheId) {
        Projet projet = trouver(projetId);
        Tache tache = tacheService.trouver(tacheId);
        projet.ajouterTache(tache);
        return tache;
    }

    public List<Tache> tachesDe(Long projetId) {
        trouver(projetId);
        return taches.findByProjetId(projetId).stream().sorted().toList();
    }

    @Transactional
    public void supprimer(Long id) {
        projets.delete(trouver(id));
    }
}
