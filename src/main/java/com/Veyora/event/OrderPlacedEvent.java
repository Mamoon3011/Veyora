package com.Veyora.event;

import com.Veyora.dto.OrderResponse;

public record OrderPlacedEvent(String recipientEmail, OrderResponse order) {
}
