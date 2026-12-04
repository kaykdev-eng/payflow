package com.payflow.payflow.transfer;

import com.payflow.payflow.shared.Money;
import com.payflow.payflow.wallet.Wallet;
import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SourceType;
import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "transfers")
@Getter
public class Transfer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payer_wallet_id")
    private Wallet payer;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payee_wallet_id")
    private Wallet payee;
    @Embedded
    private Money amount;
    @Enumerated(EnumType.STRING)
    private TransferStatus status = TransferStatus.PENDING;
    private String idempotencyKey;
    @CreationTimestamp(source = SourceType.DB)
    @Column(updatable = false, nullable = false)
    private LocalDateTime createdAt;

    protected Transfer() {
    }

    public Transfer(Wallet payer, Wallet payee, Money amount, String idempotencyKey) {
        this.payer = Objects.requireNonNull(payer, "Payer cannot be null");
        this.payee = Objects.requireNonNull(payee, "Payee cannot be null");
        if (amount == null || amount.isZero()) {
            throw new IllegalArgumentException("Transfer amount must be greater than zero.");
        }
        this.amount = amount;
        Assert.hasText(idempotencyKey, "IdempotencyKey cannot be Blank");
        this.idempotencyKey = idempotencyKey;
        requireDifferentWallets(payer, payee);
    }

    private void requireDifferentWallets(Wallet walletA, Wallet walletB) {
        if (walletA.getId().equals(walletB.getId())) {
            throw new SelfTransferException("Payer and payee must be different wallets");
        }
    }

    public boolean matches(Long payerId, Long payeeId, Money amount) {
       return Objects.equals(payer.getId(), payerId)
               && Objects.equals(payee.getId(), payeeId)
               && this.amount.equals(amount);
    }

    public void complete() {
        this.status = TransferStatus.COMPLETED;
    }
}
