package com.payflow.payflow.transfer;

import com.payflow.payflow.outbox.EventType;
import com.payflow.payflow.outbox.OutboxEvent;
import com.payflow.payflow.outbox.OutboxEventsRepository;
import com.payflow.payflow.pix.PixKey;
import com.payflow.payflow.pix.PixKeyRepository;
import com.payflow.payflow.shared.Money;
import com.payflow.payflow.shared.ResourceNotFoundException;
import com.payflow.payflow.wallet.Wallet;
import com.payflow.payflow.wallet.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class TransferService {
    private final TransferRepository repository;
    private final PixKeyRepository pixKeyRepository;
    private final WalletRepository walletRepository;
    private final OutboxEventsRepository outboxEventRepository;
    private final JsonMapper jsonMapper;

    public TransferService(TransferRepository repository, PixKeyRepository pixKeyRepository, WalletRepository walletRepository, OutboxEventsRepository outboxEventsRepository, JsonMapper jsonMapper) {
        this.repository = repository;
        this.pixKeyRepository = pixKeyRepository;
        this.walletRepository = walletRepository;
        this.outboxEventRepository = outboxEventsRepository;
        this.jsonMapper = jsonMapper;
    }

    @Transactional
    public Transfer register(TransferRequest request, String idempotencyKey) {
        PixKey pix = pixKeyRepository.findByKeyValue(request.payeeKeyValue()).orElseThrow(() -> new ResourceNotFoundException("Key value not found"));
        Long payerId = request.payerWalletId();
        Long payeeId = pix.getWallet().getId();
        Money money = Money.of(request.amount());

        if (payerId.equals(payeeId)) {
            throw new SelfTransferException("Payer and payee must be different wallets");
        }

        Long maxId = Math.max(payerId, payeeId);
        Long minId = Math.min(payerId, payeeId);

        Wallet walletA = walletRepository.findByIdForUpdate(minId).orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));
        Wallet walletB = walletRepository.findByIdForUpdate(maxId).orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));

        Wallet payer = walletA.getId().equals(payerId) ? walletA : walletB;
        Wallet payee = walletB.getId().equals(payeeId) ? walletB : walletA;

        Optional<Transfer> existingTransfer = repository.findByIdempotencyKey(idempotencyKey);
        if (existingTransfer.isPresent()) {
            Transfer transfer = existingTransfer.get();

            if (!transfer.matches(payerId, payeeId, money)) {
                throw new IdempotencyKeyConflictException("Idempotency-Key already used with a different request");
            }
            return transfer;
        }

        Transfer transfer = new Transfer(payer, payee, money, idempotencyKey);
        payer.debit(money);
        payee.credit(money);
        transfer.complete();
        Transfer saved = repository.save(transfer);

        UUID eventId = UUID.randomUUID();
        TransferCompletedEvent transferEvent = new TransferCompletedEvent(eventId, saved.getId(), money.getAmount(), payerId, payeeId, Instant.now());
        String json = jsonMapper.writeValueAsString(transferEvent);

        OutboxEvent outboxEvent = new OutboxEvent(eventId, EventType.TRANSFER_COMPLETED, json);
        outboxEventRepository.save(outboxEvent);

        return saved;
    }

    @Transactional(readOnly = true)
    public TransferResponse getTransferById(Long id) {
        Transfer transfer = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Transfer not found"));
        return TransferResponse.from(transfer);
    }
}
