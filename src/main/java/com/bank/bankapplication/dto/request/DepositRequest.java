package com.bank.bankapplication.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class DepositRequest {

    @NotNull(message = "Deposit amount is required")
    @DecimalMin(
            value="0.00",
            inclusive = false,
            message = "Deposit amount must be greater than zero"
    )
    private BigDecimal amount;
}

