package com.Veyora.dto;

import java.math.BigDecimal;

public record CartTotalResponse(int totalItems, BigDecimal totalAmount) {
}
