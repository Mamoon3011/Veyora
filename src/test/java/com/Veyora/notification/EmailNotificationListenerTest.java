package com.Veyora.notification;

import com.Veyora.dto.OrderResponse;
import com.Veyora.event.OrderPlacedEvent;
import com.Veyora.event.OrderStatusUpdatedEvent;
import org.junit.jupiter.api.Test;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class EmailNotificationListenerTest {

    private final JavaMailSender mailSender = mock(JavaMailSender.class);
    private final EmailNotificationListener listener =
            new EmailNotificationListener(mailSender, "no-reply@example.test");

    @Test
    void orderPlacedNotificationContainsOrderSummary() {
        OrderResponse order = new OrderResponse(12L, LocalDateTime.now(), "PLACED",
                new BigDecimal("1499.00"), List.of());

        listener.onOrderPlaced(new OrderPlacedEvent("customer@example.test", order));

        verify(mailSender).send(argThat((SimpleMailMessage message) ->
                "customer@example.test".equals(message.getTo()[0])
                        && message.getSubject().contains("#12")
                        && message.getText().contains("1499.00")));
    }

    @Test
    void statusUpdateNotificationContainsNewStatus() {
        OrderResponse order = new OrderResponse(13L, LocalDateTime.now(), "SHIPPED",
                new BigDecimal("99.00"), List.of());

        listener.onOrderStatusUpdated(new OrderStatusUpdatedEvent("customer@example.test", order));

        verify(mailSender).send(argThat((SimpleMailMessage message) ->
                message.getText().contains("SHIPPED")));
    }
}
