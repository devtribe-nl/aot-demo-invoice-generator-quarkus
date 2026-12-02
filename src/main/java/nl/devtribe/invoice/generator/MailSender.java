package nl.devtribe.invoice.generator;

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Message;

@ApplicationScoped
public class MailSender {
    private final InvoiceMessageCreator invoiceMessageCreator;
    private final Emitter<String> mailEmitter;

    public MailSender(
            InvoiceMessageCreator invoiceMessageCreator, @Channel("communication") Emitter<String> mailEmitter) {
        this.invoiceMessageCreator = invoiceMessageCreator;
        this.mailEmitter = mailEmitter;
    }

    public void send(Mail mail) {
        Message<String> message = invoiceMessageCreator.apply(mail);
        mailEmitter.send(message);
    }
}
