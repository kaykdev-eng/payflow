package com.payflow.payflow.transfer;

import com.payflow.payflow.TestcontainersConfiguration;
import com.payflow.payflow.outbox.EventType;
import com.payflow.payflow.outbox.OutboxEvent;
import com.payflow.payflow.outbox.OutboxEventRepository;
import com.payflow.payflow.pix.PixKey;
import com.payflow.payflow.pix.PixKeyRepository;
import com.payflow.payflow.pix.PixKeyType;
import com.payflow.payflow.shared.Money;
import com.payflow.payflow.shared.ResourceNotFoundException;
import com.payflow.payflow.user.User;
import com.payflow.payflow.user.UserRepository;
import com.payflow.payflow.user.UserType;
import com.payflow.payflow.wallet.Wallet;
import com.payflow.payflow.wallet.WalletRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.List;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class TransferServiceIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private PixKeyRepository pixKeyRepository;

    @Autowired
    private TransferRepository transferRepository;

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private TransferService service;

    @BeforeEach
    void setUp() {
        outboxEventRepository.deleteAll();
        transferRepository.deleteAll();
    }


    @Test
    void shouldTransferMoneyBetweenWallets() {
        // User & Wallet of Ana
        User userX = new User("Ana", "85125776572", "ana@gmail.com", "123456789", UserType.COMMON);
        userRepository.save(userX);
        Wallet walletX = new Wallet(userX);
        walletX.credit(Money.of("100.00"));
        Wallet payerWallet = walletRepository.save(walletX);

        // User && Wallet && PixKey of Bruno
        User userY = new User("Bruno", "85125776543", "bruno@gmail.com", "123456789", UserType.COMMON);
        userRepository.save(userY);
        Wallet walletY = new Wallet(userY);
        walletRepository.save(walletY);
        PixKey pixKey = new PixKey(walletY, PixKeyType.CPF, "85125776543");
        pixKeyRepository.save(pixKey);

        // TransferRequest
        TransferRequest transferRequest = new TransferRequest(payerWallet.getId(), pixKey.getKeyValue(), new BigDecimal("30.00"));

        //Transfer service, register the transfer
        Transfer transfer = service.register(transferRequest, "test-key");

        Wallet updatedPayerWallet = walletRepository.findById(payerWallet.getId()).orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));
        Wallet updatedPayeeWallet = walletRepository.findById(walletY.getId()).orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));
        Transfer updatedTransfer = transferRepository.findById(transfer.getId()).orElseThrow(() -> new ResourceNotFoundException("Transfer not found"));

        //OutboxEvent prepare
        List<OutboxEvent> outboxEvents = outboxEventRepository.findAll();
        assertEquals(1, outboxEvents.size());
        OutboxEvent outboxEvent = outboxEvents.get(0);

        //verify whether the ID in the payload matches the one for the transfer
        TransferCompletedEvent transferCompletedEvent = jsonMapper.readValue(outboxEvent.getPayload(), TransferCompletedEvent.class);

        assertEquals(Money.of("70.00"), updatedPayerWallet.getBalance());
        assertEquals(Money.of("30.00"), updatedPayeeWallet.getBalance());
        assertEquals(TransferStatus.COMPLETED, updatedTransfer.getStatus());
        assertEquals(Money.of("30.00"), updatedTransfer.getAmount());
        assertEquals(EventType.TRANSFER_COMPLETED, outboxEvent.getEventType());
        assertEquals(updatedTransfer.getId(), transferCompletedEvent.transferId());
    }

    @Test
    void shouldNotDuplicateTransferWhenIdempotencyKeyIsReused() {
        // User & Wallet of Bob
        User userX = new User("Bob", "85125776577", "Bob@gmail.com", "123456789", UserType.COMMON);
        userRepository.save(userX);
        Wallet walletX = new Wallet(userX);
        walletX.credit(Money.of("100.00"));
        Wallet payerWallet = walletRepository.save(walletX);

        // User && Wallet && PixKey of Marley
        User userY = new User("Marley", "85125776556", "Marley@gmail.com", "123456789", UserType.COMMON);
        userRepository.save(userY);
        Wallet walletY = new Wallet(userY);
        walletRepository.save(walletY);
        PixKey pixKey = new PixKey(walletY, PixKeyType.CPF, "85125776540");
        pixKeyRepository.save(pixKey);

        // TransferRequest
        TransferRequest transferRequest = new TransferRequest(payerWallet.getId(), pixKey.getKeyValue(), new BigDecimal("30.00"));

        //Transfer service, register the transfer
        Transfer transfer1 = service.register(transferRequest, "test-key-1");
        Transfer transfer2 = service.register(transferRequest, "test-key-1");

        Wallet updatedPayerWallet = walletRepository.findById(payerWallet.getId()).orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));

        List<Transfer> transfers = transferRepository.findAll();
        List<OutboxEvent> outboxEvents = outboxEventRepository.findAll();
        assertEquals(1, outboxEvents.size());
        assertEquals(1, transfers.size());
        assertEquals(Money.of("70.00"), updatedPayerWallet.getBalance());
    }
}
