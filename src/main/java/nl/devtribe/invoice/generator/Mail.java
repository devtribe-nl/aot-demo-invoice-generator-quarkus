package nl.devtribe.invoice.generator;

import java.util.UUID;

public record Mail(UUID id, String customer, String email, String message) {}
