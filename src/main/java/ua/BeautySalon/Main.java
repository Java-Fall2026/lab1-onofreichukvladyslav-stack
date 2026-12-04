package ua.BeautySalon;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.BeautySalon.model.BeautyClient;
import ua.BeautySalon.model.BeautyService;
import ua.BeautySalon.model.ServiceCategory;
import ua.BeautySalon.repository.BeautyClientRepository;
import ua.BeautySalon.repository.BeautyServiceRepository;
import ua.BeautySalon.repository.SortOrder;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.out.println("=== ДЕМОНСТРАЦІЯ ЛАБОРАТОРНОЇ РОБОТИ №5 ===");

        System.out.println("\n--- 1. Наповнення доменних репозиторіїв ---");
        BeautyClientRepository clientRepo = new BeautyClientRepository();
        clientRepo.addAll(List.of(
                BeautyClient.of("+380971112233", "Олена Коваль", LocalDate.of(1998, 5, 14)),
                BeautyClient.of("+380502223344", "Андрій Мельник", LocalDate.of(1985, 10, 20)),
                BeautyClient.of("+380673334455", "Олена Савчук", LocalDate.of(2001, 3, 11)),
                BeautyClient.of("+380934445566", "Світлана Бондар", LocalDate.of(1992, 12, 5))
        ));

        BeautyServiceRepository serviceRepo = new BeautyServiceRepository();
        serviceRepo.addAll(List.of(
                new BeautyService("SRV-03", "Класичний масаж", ServiceCategory.MASSAGE, 60, 1200.50),
                new BeautyService("SRV-01", "Жіноча стрижка", ServiceCategory.HAIRCUT, 50, 850.75),
                new BeautyService("SRV-02", "Чоловіча стрижка", ServiceCategory.HAIRCUT, 30, 850.25),
                new BeautyService("SRV-04", "СПА-обгортання", ServiceCategory.MASSAGE, 90, 1800.00)
        ));
        System.out.println("Клієнтів у репозиторії: " + clientRepo.size() + ", послуг: " + serviceRepo.size());

        System.out.println("\n--- 2. Сортування (природний порядок та доменні критерії) ---");
        System.out.println("Клієнти (природний порядок): " + clientRepo.findAllSorted(Comparator.naturalOrder()));
        System.out.println("Клієнти (за датою народження DESC, потім ім'я): " + clientRepo.findAllSortedByBirthDateDescThenName());
        System.out.println("Послуги (за ціною ASC, дробові значення): " + serviceRepo.findAllSortedByPriceAsc());
        System.out.println("Послуги (багаторівневе: категорія ASC, ціна DESC, назва ASC): " + serviceRepo.findAllSortedByCategoryThenPriceDesc());

        System.out.println("\n--- 3. Сортування за ключем (ASC / DESC) ---");
        System.out.println("Послуги за кодом ASC: " + serviceRepo.findAllSortedByIdentity(SortOrder.ASC));
        System.out.println("Послуги за кодом DESC: " + serviceRepo.findAllSortedByIdentity(SortOrder.DESC));

        System.out.println("\n--- 4. TreeSet із компаратором лише за категорією ---");
        Set<BeautyService> categoryTreeSet = new TreeSet<>(Comparator.comparing(BeautyService::getCategory));
        BeautyService haircut1 = new BeautyService("SRV-01", "Жіноча стрижка", ServiceCategory.HAIRCUT, 50, 850.75);
        BeautyService haircut2 = new BeautyService("SRV-02", "Чоловіча стрижка", ServiceCategory.HAIRCUT, 30, 500.00);
        categoryTreeSet.add(haircut1);
        categoryTreeSet.add(haircut2);
        System.out.println("haircut1.equals(haircut2) = " + haircut1.equals(haircut2));
        System.out.println("Розмір TreeSet після додавання двох різних послуг однієї категорії: " + categoryTreeSet.size());
        System.out.println("Вміст TreeSet: " + categoryTreeSet);

        System.out.println("\n--- 5. Пошуки через Stream API ---");
        System.out.println("Клієнти з ім'ям 'Олена': " + clientRepo.findByNameContaining("Олена"));
        System.out.println("Клієнти, народжені у 1990..2000: " + clientRepo.findByBirthDateRange(LocalDate.of(1990, 1, 1), LocalDate.of(2000, 12, 31)));
        System.out.println("Клієнти з префіксом '+38067' після 1995 року: " + clientRepo.findByPhonePrefixAndBornAfter("+38067", LocalDate.of(1995, 1, 1)));
        System.out.println("Унікальні роки народження клієнтів: " + clientRepo.findDistinctBirthYears());
        System.out.println("Послуги в діапазоні цін 800..1300: " + serviceRepo.findByPriceRange(800, 1300));
        System.out.println("Послуги зі словом 'стрижка': " + serviceRepo.findByNameContaining("стрижка"));
        System.out.println("Найдешевша послуга категорії (стрижка): " + serviceRepo.findFirstCheapestInCategory(ServiceCategory.HAIRCUT)
                .map(s -> s.getName() + " - " + s.getPrice() + " UAH").orElse("не знайдено"));
        // Demonstrate sorting clients by name
        System.out.println("Клієнти, відсортовані за іменем: ");
        clientRepo.findAllSortedByName()
                .forEach(c -> System.out.println(c.name() + " (" + c.phone() + ")"));
        System.out.println("Масажі до 60 хв: " + serviceRepo.findByCategoryAndMaxDuration(ServiceCategory.MASSAGE, 60));
        System.out.println("Топ-2 найдешевші послуги: " + serviceRepo.findTopCheapestServices(2));
        System.out.println("Унікальні категорії послуг: " + serviceRepo.findDistinctCategories());

        System.out.println("\n--- 6. Робота з Optional без isPresent() + get() ---");
        Optional<BeautyClient> existingClient = clientRepo.findFirstByNameContaining("Андрій");
        existingClient.map(BeautyClient::name).ifPresent(name -> System.out.println("Знайдений клієнт через map + ifPresent: " + name));

        Optional<BeautyClient> missingClient = clientRepo.findFirstByNameContaining("Неіснуючий");
        String fallbackName = missingClient.map(BeautyClient::name).orElseGet(() -> "Клієнта не знайдено (orElseGet)");
        System.out.println("Результат відсутнього пошуку: " + fallbackName);

        System.out.println("\n--- 7. Групування та агрегація ---");
        Map<ServiceCategory, List<BeautyService>> byCategory = serviceRepo.groupByCategory();
        Map<ServiceCategory, Double> avgPriceByCategory = serviceRepo.averagePriceByCategory();
        double totalCatalogPrice = serviceRepo.calculateTotalCatalogPrice();
        System.out.println("Послуги по категоріях: " + byCategory);
        System.out.println("Середня ціна по категоріях: " + avgPriceByCategory);
        System.out.println("Загальна вартість каталогу (reduce): " + totalCatalogPrice);

        System.out.println("\n--- 8. Спроба використати один Stream двічі ---");
        Stream<BeautyService> serviceStream = serviceRepo.stream();
        long count = serviceStream.count();
        System.out.println("Перше споживання стріму (count): " + count);
        try {
            long secondCount = serviceStream.count();
            System.out.println("Друге споживання: " + secondCount);
        } catch (IllegalStateException e) {
            log.error("Attempted to reuse an already consumed stream -> {}", e.getMessage(), e);
            System.out.println("Перехоплено виключення повторного використання стріму: " + e.getMessage());
        }

        System.out.println("\n=== РОБОТУ ПРОГРАМИ ЗАВЕРШЕНО УСПІШНО ===");
    }
}