package fr.codingfactory.kanban.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;

public interface TacheRepository extends JpaRepository<Tache, Long> {
    List<Tache> findByStatut(Statut statut);
    List<Tache> findByAssigneId(Long utilisateurId);
    List<Tache> findByTitreContainingIgnoreCase(String mot);
    long countByStatut(Statut statut);
}