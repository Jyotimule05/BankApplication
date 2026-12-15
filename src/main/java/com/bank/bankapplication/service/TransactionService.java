package com.bank.bankapplication.service;

import com.bank.bankapplication.dto.response.TransactionResponseDto;

import java.util.List;

public interface TransactionService {

    List<TransactionResponseDto> getMyTransaction();
}
