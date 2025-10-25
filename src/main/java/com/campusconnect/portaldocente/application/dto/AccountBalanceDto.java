package com.campusconnect.portaldocente.application.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record AccountBalanceDto(BigDecimal balance) {

    public AccountBalanceDto {
        if (balance == null) {
            throw new IllegalArgumentException("balance is required");
        }
        balance = balance.setScale(2, RoundingMode.HALF_UP);
    }
}
