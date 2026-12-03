package ua.BeautySalon.model;

import ua.BeautySalon.util.BeautySalonUtils;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.Objects;

public record BeautyClient (String phone, String name, LocalDate birthDate) implements Comparable<BeautyClient> {

    private static final Comparator<BeautyClient> NATURAL_ORDER = Comparator.comparing(BeautyClient::name).thenComparing(BeautyClient::phone).thenComparing(BeautyClient::birthDate);

    public BeautyClient {
        phone = BeautySalonUtils.validateNotBlank(BeautySalonUtils.normalize(phone), "Client phone");
        name = BeautySalonUtils.validateNotBlank(BeautySalonUtils.normalize(name), "Client name");
        birthDate = BeautySalonUtils.validateBirthDate(birthDate);
    }

    public static BeautyClient of(String phone, String name, LocalDate birthDate){
        return new BeautyClient(phone, name, birthDate);
    }

    @Override
    public int compareTo(BeautyClient other) {
        Objects.requireNonNull(other, "Client to compare must not be null");
        return NATURAL_ORDER.compare(this, other);
    }
}
