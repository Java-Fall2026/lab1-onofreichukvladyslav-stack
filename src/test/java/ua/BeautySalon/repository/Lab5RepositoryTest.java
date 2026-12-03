package ua.BeautySalon.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ua.BeautySalon.model.BeautyClient;
import ua.BeautySalon.model.BeautyService;
import ua.BeautySalon.model.ServiceCategory;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Lab 5 domain repositories, sorting, and Stream API tests")
class Lab5RepositoryTest {

    private BeautyClientRepository clientRepo;
    private BeautyServiceRepository serviceRepo;

    @BeforeEach
    void setUp() {
        clientRepo = new BeautyClientRepository();
        clientRepo.addAll(List.of(
                BeautyClient.of("+380971112233", "Олена Коваль", LocalDate.of(1998, 5, 14)),
                BeautyClient.of("+380502223344", "Андрій Мельник", LocalDate.of(1985, 10, 20)),
                BeautyClient.of("+380673334455", "Олена Савчук", LocalDate.of(2001, 3, 11))
        ));

        serviceRepo = new BeautyServiceRepository();
        serviceRepo.addAll(List.of(
                new BeautyService("SRV-03", "Масаж спини", ServiceCategory.MASSAGE, 60, 1200.50),
                new BeautyService("SRV-01", "Стрижка А", ServiceCategory.HAIRCUT, 45, 500.75),
                new BeautyService("SRV-02", "Стрижка Б", ServiceCategory.HAIRCUT, 30, 500.25)
        ));
    }

    @Test
    @DisplayName("1. Natural order via Collections.sort produces expected sequence")
    void testNaturalOrderCollectionsSort() {
        List<BeautyClient> clients = new ArrayList<>(clientRepo.findAll());
        Collections.sort(clients);

        assertEquals("Андрій Мельник", clients.get(0).name());
        assertEquals("Олена Коваль", clients.get(1).name());
        assertEquals("Олена Савчук", clients.get(2).name());
    }

    @Test
    @DisplayName("2. Multilevel comparator orders ties on primary key by secondary key")
    void testMultilevelComparator() {
        BeautyClientRepository repo = new BeautyClientRepository();
        LocalDate sameDate = LocalDate.of(1995, 1, 1);
        repo.add(BeautyClient.of("+380501111111", "Яна", sameDate));
        repo.add(BeautyClient.of("+380502222222", "Аліна", sameDate));

        List<BeautyClient> sorted = repo.findAllSortedByBirthDateDescThenName();

        assertEquals("Аліна", sorted.get(0).name());
        assertEquals("Яна", sorted.get(1).name());
    }

    @Test
    @DisplayName("3. findAllSortedByIdentity ASC and DESC return mutually reversed lists")
    void testFindAllSortedByIdentityAscAndDesc() {
        List<BeautyService> asc = serviceRepo.findAllSortedByIdentity(SortOrder.ASC);
        List<BeautyService> desc = serviceRepo.findAllSortedByIdentity(SortOrder.DESC);

        assertEquals(List.of("SRV-01", "SRV-02", "SRV-03"),
                asc.stream().map(BeautyService::getServiceCode).toList());
        assertEquals(asc.reversed(), desc);
    }

    @Test
    @DisplayName("4. Services with fractional price difference less than 1.0 sort accurately")
    void testFractionalPriceDifferenceSorting() {
        List<BeautyService> sorted = serviceRepo.findAllSortedByPriceAsc();

        assertEquals("SRV-02", sorted.get(0).getServiceCode());
        assertEquals("SRV-01", sorted.get(1).getServiceCode());
        assertEquals(500.25, sorted.get(0).getPrice());
        assertEquals(500.75, sorted.get(1).getPrice());
    }

    @Test
    @DisplayName("5. TreeSet with comparator inconsistent with equals treats comparator ties as duplicates")
    void testTreeSetInconsistentComparatorBehavior() {
        Set<BeautyService> set = new TreeSet<>(Comparator.comparing(BeautyService::getCategory));
        BeautyService first = new BeautyService("SRV-01", "Стрижка А", ServiceCategory.HAIRCUT, 45, 500.75);
        BeautyService second = new BeautyService("SRV-02", "Стрижка Б", ServiceCategory.HAIRCUT, 30, 500.25);

        assertNotEquals(first, second);
        set.add(first);
        set.add(second);

        assertEquals(1, set.size());
    }

    @Test
    @DisplayName("6. Range and two-condition searches filter boundaries and partial matches accurately")
    void testRangeAndCombinedSearches() {
        List<BeautyService> inRange = serviceRepo.findByPriceRange(500.30, 1200.50);
        assertEquals(2, inRange.size());
        assertFalse(inRange.stream().anyMatch(s -> s.getServiceCode().equals("SRV-02")));

        List<BeautyService> combined = serviceRepo.findByCategoryAndMaxDuration(ServiceCategory.HAIRCUT, 35);
        assertEquals(1, combined.size());
        assertEquals("SRV-02", combined.get(0).getServiceCode());

        List<BeautyClient> clients = clientRepo.findByPhonePrefixAndBornAfter("+38067", LocalDate.of(2000, 1, 1));
        assertEquals(1, clients.size());
        assertEquals("Олена Савчук", clients.get(0).name());
    }

    @Test
    @DisplayName("7. Single-object search returns Optional.empty() when no match exists")
    void testSingleObjectSearchReturnsEmpty() {
        Optional<BeautyClient> missing = clientRepo.findFirstByNameContaining("Неіснуючий");
        assertTrue(missing.isEmpty());
    }

    @Test
    @DisplayName("8. groupingBy returns expected number of groups and expected group size")
    void testGroupingByCategory() {
        Map<ServiceCategory, List<BeautyService>> groups = serviceRepo.groupByCategory();

        assertEquals(2, groups.size());
        assertEquals(2, groups.get(ServiceCategory.HAIRCUT).size());
        assertEquals(1, groups.get(ServiceCategory.MASSAGE).size());
    }

    @Test
    @DisplayName("9. Aggregation on empty repository does not throw and returns 0.0")
    void testAggregationOnEmptyRepository() {
        BeautyServiceRepository emptyRepo = new BeautyServiceRepository();
        assertEquals(0.0, emptyRepo.calculateTotalCatalogPrice());
        assertTrue(emptyRepo.averagePriceByCategory().isEmpty());
    }

    @Test
    @DisplayName("10. Reusing a consumed Stream throws IllegalStateException")
    void testStreamReuseThrowsException() {
        Stream<BeautyClient> stream = clientRepo.stream();
        assertEquals(3, stream.count());

        assertThrows(IllegalStateException.class, stream::count);
    }

    @Test
    @DisplayName("11. Text search matches partial case-insensitive queries in both repositories")
    void testTextSearchInBothRepositories() {
        List<BeautyClient> clients = clientRepo.findByNameContaining("олена");
        assertEquals(2, clients.size());
        assertTrue(clients.stream().allMatch(c -> c.name().contains("Олена")));

        List<BeautyService> services = serviceRepo.findByNameContaining("стрижка");
        assertEquals(2, services.size());
        assertFalse(services.stream().anyMatch(s -> s.getServiceCode().equals("SRV-03")));

        assertTrue(clientRepo.findByNameContaining("Неіснуючий").isEmpty());
    }

    @Test
    @DisplayName("12. Birth date range search includes boundaries and excludes out-of-range clients")
    void testClientBirthDateRangeSearch() {
        LocalDate from = LocalDate.of(1998, 5, 14);
        LocalDate to = LocalDate.of(2000, 12, 31);

        List<BeautyClient> found = clientRepo.findByBirthDateRange(from, to);

        assertEquals(1, found.size());
        assertEquals("Олена Коваль", found.get(0).name());
    }
}