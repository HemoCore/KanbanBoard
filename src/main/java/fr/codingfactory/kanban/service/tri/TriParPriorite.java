package fr.codingfactory.kanban.service.tri;

import org.springframework.data.domain.Sort;

/** Reproduit en base l'ordre naturel de Tache (ORDRE_NATUREL). */
public class TriParPriorite implements StrategieTri {
    @Override
    public Sort obtenirTri() {
        return Sort.by(
                Sort.Order.desc("poidsPriorite"),          // CRITIQUE d'abord
                Sort.Order.asc("echeance").nullsLast(),    // sans date à la fin
                Sort.Order.asc("id"));                     // départage stable
    }
}