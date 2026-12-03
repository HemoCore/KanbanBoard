package fr.codingfactory.kanban.service.tri;

import org.springframework.data.domain.Sort;

public class TriParStatut implements StrategieTri{
    @Override
    public Sort obtenirTri() {
        // Statut, puis titre, puis id pour départager les égalités (pagination stable)
        return Sort.by("statut").ascending()
                .and(Sort.by("titre").ascending())
                .and(Sort.by("id").ascending());
    }
}
