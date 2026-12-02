package nl.devtribe.invoice.generator;

import freemarker.template.Template;
import freemarker.template.TemplateException;
import io.quarkiverse.freemarker.TemplatePath;
import io.vertx.core.json.JsonObject;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.eclipse.microprofile.reactive.messaging.Message;

import java.io.IOException;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.CompletionStage;

@ApplicationScoped
public class MailingService {

    private final Template mailTemplate;

    private final MailSender mailSender;

    public MailingService(
            @TemplatePath("freemarker/templates/mail_invoice.ftl") Template mailTemplate,

            MailSender mailSender) {

        this.mailTemplate = mailTemplate;

        this.mailSender = mailSender;
    }

    @Incoming("invoice")
    public CompletionStage<Void> process(Message<JsonObject> consumed) throws TemplateException, IOException {
        // Access the metadata
        InvoiceMessage invoice = consumed.getPayload().mapTo(InvoiceMessage.class);
        try{
        Map<String, Object> model = Map.of(
                "customer",
                        Map.of(
                                "fullName", invoice.fullName(),
                                "email", invoice.emailAddress(),
                                "street", invoice.address().street(),
                                "city", invoice.address().city()),
                "invoiceNumber", invoice.id(),
                "invoiceDate", LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")),
                "items",
                        invoice.products().stream()
                                .map(p -> Map.of(
                                        "manufacturer", p.brand(),
                                        "productName", p.equipment(),
                                        "price", p.price()))
                                .toList(),
                "totalPrice",
                        invoice.products().stream()
                                .map(InvoiceMessage.Product::price)
                                .reduce(BigDecimal.ZERO, BigDecimal::add));
        StringWriter stringWriter = new StringWriter();
        mailTemplate.process(model, stringWriter);
        Mail mail = new Mail(invoice.id(), invoice.fullName(), invoice.emailAddress(), stringWriter.toString());
        mailSender.send(mail);
        } catch (Exception e){
            consumed.nack(e);
        }
        return consumed.ack();
    }
}
