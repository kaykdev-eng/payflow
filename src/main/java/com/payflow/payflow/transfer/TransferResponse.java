package com.payflow.payflow.transfer;

import com.payflow.payflow.shared.Money;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransferResponse(
        Long id,
        Long payerId,
        Long payeeId,
        BigDecimal amount,
        TransferStatus status,
        LocalDateTime createdAt
) {
    public static TransferResponse from(Transfer entity) {
        return new TransferResponse(entity.getId(), entity.getPayer().getId(), entity.getPayee().getId(), entity.getAmount().getAmount(), entity.getStatus(), entity.getCreatedAt());
    }
}
