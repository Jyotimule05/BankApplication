package com.bank.bankapplication.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class DepositResponse {

    private String message;
    private Long accountId;
    private BigDecimal depositAmount;
    private BigDecimal updatedBalance;
    private String transactionType;
    private LocalDateTime transactionDate;
}
