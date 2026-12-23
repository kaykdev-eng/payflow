package com.payflow.payflow.notification;

import com.payflow.payflow.transfer.TransferCompletedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class NotificationSender {

    public void sendTransferCompleted(TransferCompletedEvent event) {
        log.info("📲 [MOCK NOTIFICATION] Transfer of R$ {} sent from {} to {}",
                event.amount(), event.payerWalletId(), event.payeeWalletId());
    }
}
