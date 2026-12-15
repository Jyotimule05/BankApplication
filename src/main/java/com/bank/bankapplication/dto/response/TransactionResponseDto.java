package com.bank.bankapplication.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class TransactionResponseDto {

    private  Long transactionId;

    private Long accountId;

    private BigDecimal amount;

    private String transactionType;

    private LocalDateTime transactionDate;
}
