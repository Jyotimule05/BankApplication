package com.bank.bankapplication.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class BankAccountResponse {

    private String message;
    private Long accountId;
    private String accountNumber ;
    private String accountType;
    private BigDecimal balance;
    private String status;
    private LocalDateTime createdAt;

    public BankAccountResponse(
            String message,
            Long accountId,
            String accountNumber,
            String accountType,
            BigDecimal balance,
            String status,
            LocalDateTime createdAt){

        this.message = message;
        this.accountId = accountId;
        this.accountNumber = accountNumber;
        this.accountType = accountType;
        this.balance = balance;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getaccountNumber(){
        return accountNumber;
    }
}
