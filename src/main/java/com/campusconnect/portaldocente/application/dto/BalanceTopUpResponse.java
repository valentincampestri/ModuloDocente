package com.campusconnect.portaldocente.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record BalanceTopUpResponse(String message,
                                   @JsonProperty("new_balance") BigDecimal newBalance) {
}