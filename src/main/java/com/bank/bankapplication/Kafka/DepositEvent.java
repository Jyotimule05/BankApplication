package com.bank.bankapplication.Kafka;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DepositEvent(
        Long accountId,
        String accountNumber,
        BigDecimal amount,
        BigDecimal balance,
        LocalDateTime transactionDate
) {
}
