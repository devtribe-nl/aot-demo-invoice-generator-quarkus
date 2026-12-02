package nl.devtribe.invoice.generator;

import io.smallrye.reactive.messaging.rabbitmq.OutgoingRabbitMQMetadata;
import jakarta.inject.Singleton;
import org.eclipse.microprofile.reactive.messaging.Message;
import org.eclipse.microprofile.reactive.messaging.Metadata;

import java.util.function.Function;

@Singleton
public class InvoiceMessageCreator implements Function<Mail, Message<String>> {
    @Override
    public Message<String> apply(Mail mail) {
        return Message.of(
                mail.message(),
                Metadata.of(OutgoingRabbitMQMetadata.builder()
                        .withRoutingKey("mail")
                        .withContentType("application/html")
                        .withHeader("invoice.id", mail.id().toString())
                        .withHeader("recipient.name", mail.customer())
                        .withHeader("recipient.email", mail.email())
                        .build()));
    }
}
