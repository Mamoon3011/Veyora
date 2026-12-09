package com.Veyora.event;

import com.Veyora.dto.OrderResponse;

public record OrderStatusUpdatedEvent(String recipientEmail, OrderResponse order) {
}
