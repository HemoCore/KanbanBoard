package fr.codingfactory.kanban.repository;

import fr.codingfactory.kanban.model.Projet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProjetRepository extends JpaRepository<Projet, Long> {
    boolean existsByNomIgnoreCase(String nom);
    Optional<Projet> findByNomIgnoreCase(String nom);
}
