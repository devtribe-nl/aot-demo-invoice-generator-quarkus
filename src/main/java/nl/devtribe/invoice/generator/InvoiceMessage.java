package nl.devtribe.invoice.generator;

import io.quarkus.runtime.annotations.RegisterForReflection;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RegisterForReflection
public record InvoiceMessage(UUID id, String fullName, String emailAddress, Address address, List<Product> products) {

    public record Address(String street, String city) {}

    public record Product(String brand, String equipment, BigDecimal price) {}
}
