package com.campusconnect.portaldocente.application.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record StoreOrderDto(Long orderId,
                            OffsetDateTime placedAt,
                            BigDecimal total,
                            String status,
                            List<StoreOrderItemDto> items) {

    public record StoreOrderItemDto(String product, int quantity, BigDecimal unitPrice) {
    }
}
