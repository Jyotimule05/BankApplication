package com.bank.bankapplication.Kafka;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class DepositEventListener {

    private final KafkaProducerService kafkaProducerService;

    public DepositEventListener(KafkaProducerService kafkaProducerService){
        this.kafkaProducerService = kafkaProducerService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleDeposit(DepositEvent event){

        String message = "DEPOSIT SUCCESSFUL"
                + " | Account ID: " + event.accountId()
                + " | Account Number: " + event.accountNumber()
                + " | Amount: " + event.amount()
                + " | Balance: " + event.balance()
                + " | Date: " + event.transactionDate();

        kafkaProducerService.sendMessage(message);
    }
}
