package com.payflow.payflow.transfer;

import java.math.BigDecimal;

public record TransferRequest(
        Long payerWalletId,
        String payeeKeyValue,
        BigDecimal amount
) {
}
