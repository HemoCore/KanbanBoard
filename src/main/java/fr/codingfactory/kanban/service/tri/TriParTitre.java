package fr.codingfactory.kanban.service.tri;

import org.springframework.data.domain.Sort;

public class TriParTitre implements StrategieTri{
    @Override
    public Sort obtenirTri() {
        // Titre A → Z, puis id pour départager les égalités (pagination stable)
        return Sort.by("titre").ascending()
                .and(Sort.by("id").ascending());
    }
}
