package ua.BeautySalon.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.BeautySalon.model.BeautyService;
import ua.BeautySalon.model.ServiceCategory;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;


public class BeautyServiceRepository extends GenericRepository<BeautyService> {

    private static final Logger log = LoggerFactory.getLogger(BeautyServiceRepository.class);

    public BeautyServiceRepository() {
        super("services", BeautyService::getServiceCode);
    }

    public List<BeautyService> findAllSortedByPriceAsc() {
        Comparator<BeautyService> comparator = Comparator.comparingDouble(BeautyService::getPrice)
                .thenComparing(BeautyService::getName, Comparator.nullsLast(String::compareToIgnoreCase));

        List<BeautyService> result = findAllSorted(comparator);
        log.info("Sorted '{}' by price (ASC) then name -> {} items", getName(), result.size());
        return result;
    }

    public List<BeautyService> findAllSortedByCategoryThenPriceDesc() {
        Comparator<BeautyService> comparator = Comparator.comparing(BeautyService::getCategory, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(Comparator.comparingDouble(BeautyService::getPrice).reversed())
                .thenComparing(BeautyService::getName, Comparator.nullsLast(String::compareToIgnoreCase));

        List<BeautyService> result = findAllSorted(comparator);
        log.info("Sorted '{}' by category (ASC), price (DESC), name (ASC) -> {} items", getName(), result.size());
        return result;
    }

    public List<BeautyService> findByNameContaining(String query) {
        if (query == null || query.isBlank()) {
            log.warn("Search in '{}' by name failed: blank query", getName());
            return List.of();
        }
        String normalized = query.trim().toLowerCase();
        List<BeautyService> result = stream()
                .filter(service -> service.getName().toLowerCase().contains(normalized))
                .sorted()
                .toList();

        logSearchResult("name containing '" + query + "'", result.size());
        return result;
    }

    public List<BeautyService> findByPriceRange(double minPrice, double maxPrice) {
        if (minPrice < 0 || maxPrice < minPrice) {
            throw new IllegalArgumentException("Invalid price range: [" + minPrice + ", " + maxPrice + "]");
        }
        List<BeautyService> result = stream()
                .filter(service -> service.getPrice() >= minPrice && service.getPrice() <= maxPrice)
                .sorted(Comparator.comparingDouble(BeautyService::getPrice).thenComparing(BeautyService::getServiceCode))
                .toList();

        logSearchResult("price in [" + minPrice + " .. " + maxPrice + "]", result.size());
        return result;
    }

    public List<BeautyService> findByCategoryAndMaxDuration(ServiceCategory category, int maxDurationMinutes) {
        Objects.requireNonNull(category, "Category must not be null");
        if (maxDurationMinutes <= 0) {
            throw new IllegalArgumentException("Max duration must be positive");
        }

        List<BeautyService> result = stream()
                .filter(service -> service.getCategory() == category && service.getDurationMinutes() <= maxDurationMinutes)
                .sorted(Comparator.comparingInt(BeautyService::getDurationMinutes)
                .thenComparing(BeautyService::getName))
                .toList();

        logSearchResult("category=" + category + " AND duration<=" + maxDurationMinutes, result.size());
        return result;
    }

    public Optional<BeautyService> findFirstCheapestInCategory(ServiceCategory category) {
        Objects.requireNonNull(category, "Category must not be null");

        Optional<BeautyService> result = stream()
                .filter(service -> service.getCategory() == category)
                .sorted(Comparator.comparingDouble(BeautyService::getPrice)
                .thenComparing(BeautyService::getServiceCode))
                .findFirst();

        logSearchResult("cheapest in category=" + category, result.isPresent() ? 1 : 0);
        return result;
    }

    public List<BeautyService> findTopCheapestServices(int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("Limit must be positive");
        }
        List<BeautyService> result = stream()
                .sorted(Comparator.comparingDouble(BeautyService::getPrice)
                .thenComparing(BeautyService::getServiceCode))
                .limit(limit)
                .toList();

        logSearchResult("top " + limit + " cheapest services", result.size());
        return result;
    }

    public List<ServiceCategory> findDistinctCategories() {
        List<ServiceCategory> categories = stream().map(BeautyService::getCategory)
                .distinct()
                .sorted()
                .toList();

        logSearchResult("distinct categories", categories.size());
        return categories;
    }

    public Map<ServiceCategory, List<BeautyService>> groupByCategory() {
        Map<ServiceCategory, List<BeautyService>> grouped = stream().collect(Collectors.groupingBy(BeautyService::getCategory));
        log.info("Grouped '{}' by category -> {} groups", getName(), grouped.size());
        return grouped;
    }

    public Map<ServiceCategory, Double> averagePriceByCategory() {
        Map<ServiceCategory, Double> averages = stream()
                .collect(Collectors.groupingBy(BeautyService::getCategory, Collectors.averagingDouble(BeautyService::getPrice)));
        log.info("Computed average price per category in '{}' -> {} groups", getName(), averages.size());
        return averages;
    }

    public double calculateTotalCatalogPrice() {
        double total = stream()
                .map(BeautyService::getPrice)
                .reduce(0.0, Double::sum);
        log.info("Calculated total catalog price in '{}': {}", getName(), total);
        return total;
    }

    private void logSearchResult(String criterion, int count) {
        if (count == 0) {
            log.warn("Search in '{}' by [{}] returned 0 items", getName(), criterion);
        } else {
            log.info("Search in '{}' by [{}] found {} items", getName(), criterion, count);
        }
    }
}