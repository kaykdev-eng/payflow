package com.payflow.payflow.transfer;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransferCompletedEvent(
        UUID eventId,
        Long transferId,
        BigDecimal amount,
        Long payerWalletId,
        Long payeeWalletId,
        Instant occurredAt
) {
}
