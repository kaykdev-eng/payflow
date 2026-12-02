package com.payflow.payflow.transfer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TransferRequest(
        @NotNull
        Long payerWalletId,
        @NotBlank
        String payeeKeyValue,
        @NotNull
        @Positive
        BigDecimal amount
) {
}
