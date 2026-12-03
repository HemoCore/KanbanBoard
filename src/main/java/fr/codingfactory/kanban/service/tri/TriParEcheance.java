package fr.codingfactory.kanban.service.tri;

import org.springframework.data.domain.Sort;

public class TriParEcheance implements StrategieTri{
    @Override
    public Sort obtenirTri() {
        // La plus proche d'abord, les tâches sans échéance à la fin,
        // puis id pour départager les égalités (pagination stable)
        return Sort.by(
                Sort.Order.asc("echeance").nullsLast(),
                Sort.Order.asc("id"));
    }
}
