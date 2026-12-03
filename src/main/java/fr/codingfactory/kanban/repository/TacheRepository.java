package fr.codingfactory.kanban.repository;

import java.time.LocalDate;
import java.util.List;

import fr.codingfactory.kanban.model.ChargeUtilisateur;
import fr.codingfactory.kanban.model.Priorite;
import org.springframework.data.jpa.repository.JpaRepository;

import fr.codingfactory.kanban.model.Statut;
import fr.codingfactory.kanban.model.Tache;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.domain.Sort;

public interface TacheRepository extends JpaRepository<Tache, Long> {
    List<Tache> findByStatut(Statut statut);
    List<Tache> findByAssigneId(Long utilisateurId);
    List<Tache> findByProjetId(Long projetId);
    List<Tache> findByTitreContainingIgnoreCase(String mot);
    long countByStatut(Statut statut);
    long countByAssigneIdAndStatut(Long utilisateurId, Statut statut);

    @Override
    @EntityGraph(attributePaths = {"assigne", "projet", "etiquettes"})
    List<Tache> findAll(Sort sort);

    @Query("""
        select distinct t from Tache t
          left join t.assigne a
          left join t.etiquettes e
        where (:statut is null or t.statut = :statut)
          and (:priorite is null or t.priorite = :priorite)
          and (:assigneId is null or a.id = :assigneId)
          and (:mot is null or lower(t.titre) like lower(concat('%', :mot, '%')))
          and (:etiquette is null or lower(e) = :etiquette)
        """)
    List<Tache> rechercher(
            @Param("statut") Statut statut,
            @Param("priorite") Priorite priorite,
            @Param("assigneId") Long assigneId,
            @Param("mot") String mot,
            @Param("etiquette") String etiquette);


    @Query("""
        select new fr.codingfactory.kanban.model.ChargeUtilisateur(
            a.id, a.nom, count(t)
        )
        from Tache t
        join t.assigne a
        where t.statut <> :statut
        group by a.id, a.nom
        order by a.nom
        """)
    List<ChargeUtilisateur> chargeParUtilisateur(
            @Param("statut") Statut statut);

    @Query("""
        select t from Tache t
        where t.echeance < :date
          and t.statut <> :statut
        order by t.echeance asc
        """)
    List<Tache> enRetard(
            @Param("date") LocalDate date,
            @Param("statut") Statut statut);


}

