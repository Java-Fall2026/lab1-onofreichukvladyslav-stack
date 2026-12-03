package ua.BeautySalon.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.BeautySalon.exception.DuplicateIdentityException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Comparator;
import java.util.stream.Stream;

public class GenericRepository<T> {
    private static final Logger log = LoggerFactory.getLogger(GenericRepository.class);

    private final String name;
    private final IdentityExtractor<T> extractor;
    private final Map<String, T> storage = new LinkedHashMap<>();

    public GenericRepository(String name, IdentityExtractor<T> extractor){
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Repository name must be not blank");
        this.name = name.trim();
        this.extractor = Objects.requireNonNull(extractor, "Identity extractor must be not null");
    }

    public String getName(){
        return name;
    }

    public void add(T item){
        String identity = requireValidIdentity(item);

        if (storage.containsKey(identity)){
            String message = "Duplicate identity '" + identity + "' in repository '" + name + "'";
            log.error("Duplicate identity '{}' detected in repository '{}', throwing DuplicateIdentityException", identity, name);
            throw new DuplicateIdentityException(message);
        }

        storage.put(identity, item);
        log.info("Added item with identity '{}' to repository '{}'", identity, name);
    }

    public boolean addIfAbsent(T item){
        String identity = requireValidIdentity(item);

        if (storage.containsKey(identity)){
            log.warn("Skipped duplicate via addIfAbsent in repository '{}': identity='{}'", name, identity);
            return false;
        }

        storage.put(identity, item);
        log.info("Added item via addIfAbsent with identity '{}' to repository '{}'", identity, name);
        return true;
    }

    public void addAll(Collection<? extends T> items){
        Objects.requireNonNull(items, "Items collection must be not null");
        for (T item : items) add(item);
    }

    public boolean removeByIdentity(String identity){
        if (identity == null || identity.isBlank()){
            log.warn("Attempted to remove item with blank identity from repository '{}'", name);
            return false;
        }

        T removed = storage.remove(identity);
        if (removed == null){
            log.warn("Item with identity '{}' not found for removal in repository '{}'", identity, name);
            return false;
        }

        log.info("Removed item with identity '{}' from repository '{}'", identity, name);
        return true;
    }

    public Optional<T> findByIdentity(String identity){
        if (identity == null || identity.isBlank()) {
            log.warn("Lookup with blank identity in repository '{}'", name);
            return Optional.empty();
        }
        T found = storage.get(identity);
        if (found == null){
            log.warn("Item with identity '{}' not found in repository '{}'", identity, name);
            return Optional.empty();
        }

        return Optional.of(found);
    }

    public List<T> findAll(){
        return Collections.unmodifiableList(new ArrayList<>(storage.values()));
    }

    public int size(){
        return storage.size();
    }

    private String requireValidIdentity(T item){
        if (item == null) throw new IllegalArgumentException("Entity must not be null");

        String identity = extractor.identityOf(item);
        if (identity == null || identity.isBlank()) throw new IllegalArgumentException("Extracted identity must not be blank");

        return identity;
    }

    public List<T> findAllSorted(Comparator<T> comparator) {
        Objects.requireNonNull(comparator, "Comparator must not be null");
        return storage.values().stream().sorted(comparator).toList();
    }

    public List<T> findAllSortedByIdentity(SortOrder order) {
        Objects.requireNonNull(order, "Sort order must not be null");
        Comparator<Map.Entry<String, T>> keyComparator = order == SortOrder.DESC ? Map.Entry.<String, T>comparingByKey().reversed() : Map.Entry.comparingByKey();

        List<T> result = storage.entrySet().stream().sorted(keyComparator).map(Map.Entry::getValue).toList();

        log.info("Sorted repository '{}' by identity ({}) -> returned {} items", name, order, result.size());
        return result;
    }

    public Stream<T> stream(){
        return storage.values().stream();
    }
}
