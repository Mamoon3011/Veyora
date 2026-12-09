package com.Veyora;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;

class VeyoraSmokeTest {

    @Test
    void monetaryMultiplicationKeepsTwoDecimalPlaces() {
        BigDecimal unitPrice = new BigDecimal("2499.99");
        BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(3)).setScale(2);
        assertEquals(new BigDecimal("7499.97"), subtotal);
    }
}
