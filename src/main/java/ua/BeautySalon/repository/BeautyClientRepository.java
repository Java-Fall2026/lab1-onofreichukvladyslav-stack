package ua.BeautySalon.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.BeautySalon.model.BeautyClient;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class BeautyClientRepository extends GenericRepository<BeautyClient> {
    private static final Logger log = LoggerFactory.getLogger(BeautyClientRepository.class);

    public BeautyClientRepository() {
        super("clients", BeautyClient::phone);
    }

    public List<BeautyClient> findAllSortedByName() {
        Comparator<BeautyClient> comparator = Comparator.comparing(BeautyClient::name, Comparator.nullsLast(String::compareToIgnoreCase))
                .thenComparing(BeautyClient::phone);

        List<BeautyClient> result = findAllSorted(comparator);
        log.info("Sorted '{}' by name (ASC, case-insensitive) then phone -> {} items", getName(), result.size());
        return result;
    }

    public List<BeautyClient> findAllSortedByBirthDateDescThenName() {
        Comparator<BeautyClient> comparator = Comparator.comparing(BeautyClient::birthDate, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(BeautyClient::name);

        List<BeautyClient> result = findAllSorted(comparator);
        log.info("Sorted '{}' by birthDate (DESC) then name (ASC) -> {} items", getName(), result.size());
        return result;
    }

    public List<BeautyClient> findByNameContaining(String query) {
        if (query == null || query.isBlank()) {
            log.warn("Search in '{}' by name failed: blank query", getName());
            return List.of();
        }
        String normalized = query.trim().toLowerCase();
        List<BeautyClient> result = stream().filter(client -> client.name()
                .toLowerCase()
                .contains(normalized))
                .sorted()
                .toList();

        logSearchResult("name containing '" + query + "'", result.size());
        return result;
    }

    public List<BeautyClient> findByBirthDateRange(LocalDate from, LocalDate to) {
        Objects.requireNonNull(from, "Start date must not be null");
        Objects.requireNonNull(to, "End date must not be null");
        if (from.isAfter(to)) throw new IllegalArgumentException("Start date must not be after end date");

        List<BeautyClient> result = stream()
                .filter(client -> !client.birthDate().isBefore(from) && !client.birthDate().isAfter(to))
                .sorted(Comparator.comparing(BeautyClient::birthDate)
                .thenComparing(BeautyClient::name)).toList();
        logSearchResult("birthDate in [" + from + " .. " + to + "]", result.size());
        return result;
    }

    public List<BeautyClient> findByPhonePrefixAndBornAfter(String phonePrefix, LocalDate bornAfter) {
        Objects.requireNonNull(bornAfter, "Threshold date must not be null");
        if (phonePrefix == null || phonePrefix.isBlank()) {
            log.warn("Search in '{}' by phone prefix failed: blank prefix", getName());
            return List.of();
        }

        List<BeautyClient> result = stream()
                .filter(client -> client.phone().startsWith(phonePrefix.trim()) && client.birthDate().isAfter(bornAfter))
                .sorted()
                .toList();

        logSearchResult("phonePrefix='" + phonePrefix + "'AND bornAfter=" + bornAfter, result.size());
        return result;
    }

    public Optional<BeautyClient> findFirstByNameContaining(String query) {
        if (query == null || query.isBlank()) {
            log.warn("Single-item search in '{}' by name failed: blank query", getName());
            return Optional.empty();
        }
        String normalized = query.trim().toLowerCase();
        Optional<BeautyClient> result = stream()
                .filter(client -> client.name().toLowerCase().contains(normalized))
                .sorted()
                .findFirst();

        logSearchResult("first client with name containing '" + query + "'", result.isPresent() ? 1 : 0);
        return result;
    }

    public List<Integer> findDistinctBirthYears() {
        List<Integer> years = stream().map(client -> client.birthDate().getYear()).distinct().sorted().toList();

        logSearchResult("distinct birth years", years.size());
        return years;
    }

    private void logSearchResult(String criterion, int count) {
        if (count == 0) log.warn("Search in '{}' by [{}] returned 0 items", getName(), criterion);
        else log.info("Search in '{}' by [{}] found {} items", getName(), criterion, count);
    }
}
