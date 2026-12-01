package fr.codingfactory.kanban.repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class InMemoryRepository<T extends Identifiable<ID>, ID> implements Repository<T, ID> {

    private final Map<ID, T> data = new LinkedHashMap<>();
    private final Supplier<ID> generateurId;

    public InMemoryRepository(Supplier<ID> generateurId) {
        this.generateurId = generateurId;
    }

    @Override 
    public ID prochainId() {
        if(generateurId == null) throw new IllegalStateException("Ce repository n'a pas de generateur d'identifiants");
        return generateurId.get();
    }

    @Override
    public T save(T entite) {
        if (entite == null || entite.getId() == null) {
            throw new IllegalArgumentException("Impossible d'enregistrer une entite null ou sans identifiant");
        }
        this.data.put(entite.getId(), entite);
        return entite;
    }

    @Override
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public List<T> findAll() {
        return List.copyOf(data.values());
    }

    @Override
    public List<T> findAll(Predicate<? super T> filtre) {
        return data.values().stream().filter(filtre).toList();
    }

    @Override
    public boolean deleteById(ID id) {
        return data.remove(id) != null;
    }

    @Override
    public long count() {
        return data.size();
    }
}
