package fr.codingfactory.kanban.service;

import fr.codingfactory.kanban.model.ChargeUtilisateur;
import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import fr.codingfactory.kanban.repository.TacheRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class StatistiquesService {

    private final TacheRepository taches;

    public StatistiquesService(TacheRepository taches) {
        this.taches = taches;
    }

    public List<ChargeUtilisateur> chargeParUtilisateur() {
        return taches.chargeParUtilisateur(Statut.TERMINEE);
    }

    public List<Tache> enRetard() {
        return taches.enRetard(LocalDate.now(), Statut.TERMINEE);
    }
}