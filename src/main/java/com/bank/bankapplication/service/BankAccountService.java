package com.bank.bankapplication.service;

import com.bank.bankapplication.dto.request.CreateAccountRequest;
import com.bank.bankapplication.dto.request.DepositRequest;
import com.bank.bankapplication.dto.response.BankAccountResponse;

import java.util.List;

public interface BankAccountService {

    BankAccountResponse createAccount(CreateAccountRequest request);

    List<BankAccountResponse> getMyAccounts();

    BankAccountResponse deposit(
            Long accountId,
            DepositRequest request
    );
}
