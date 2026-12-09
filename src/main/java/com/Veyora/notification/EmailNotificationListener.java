package com.Veyora.notification;

import com.Veyora.event.OrderPlacedEvent;
import com.Veyora.event.OrderStatusUpdatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@ConditionalOnProperty(prefix = "notifications.email", name = "enabled", havingValue = "true")
public class EmailNotificationListener {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationListener.class);
    private final JavaMailSender mailSender;
    private final String fromAddress;

    public EmailNotificationListener(
            JavaMailSender mailSender,
            @Value("${notifications.email.from:no-reply@veyora.local}") String fromAddress) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderPlaced(OrderPlacedEvent event) {
        String subject = "Your Veyora order #" + event.order().orderId() + " is confirmed";
        String body = """
                Thank you for shopping with Veyora.

                Order: #%s
                Status: %s
                Total: INR %s

                We will keep you updated as your order moves through fulfilment.
                """.formatted(event.order().orderId(), event.order().status(), event.order().totalAmount());
        send(event.recipientEmail(), subject, body);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderStatusUpdated(OrderStatusUpdatedEvent event) {
        String subject = "Veyora order #" + event.order().orderId() + " update";
        String body = """
                Your order status has changed.

                Order: #%s
                New status: %s
                Order total: INR %s
                """.formatted(event.order().orderId(), event.order().status(), event.order().totalAmount());
        send(event.recipientEmail(), subject, body);
    }

    private void send(String recipient, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(recipient);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Veyora notification email sent to {}", recipient);
        } catch (MailException exception) {
            // Email delivery must not roll back an already committed order.
            log.error("Could not send Veyora notification email to {}", recipient, exception);
        }
    }
}
