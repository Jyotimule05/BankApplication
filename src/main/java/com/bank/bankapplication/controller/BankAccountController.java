package com.bank.bankapplication.controller;

import com.bank.bankapplication.dto.request.CreateAccountRequest;
import com.bank.bankapplication.dto.request.DepositRequest;
import com.bank.bankapplication.dto.response.BankAccountResponse;
import com.bank.bankapplication.service.BankAccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class BankAccountController {

    private final BankAccountService bankAccountService;

    public BankAccountController(BankAccountService bankAccountService){
        this.bankAccountService = bankAccountService;
    }

    @PostMapping
    public ResponseEntity<BankAccountResponse> createAccount(
            @Valid @RequestBody CreateAccountRequest request){

        BankAccountResponse response=
                bankAccountService.createAccount(request);
                return ResponseEntity.status(HttpStatus.CREATED)
                        .body(response);

    }

    @GetMapping("/my-accounts")
    public ResponseEntity<List<BankAccountResponse>> getMyAccounts(){

        List<BankAccountResponse> accounts =
                bankAccountService.getMyAccounts();

        return ResponseEntity.ok(accounts);
    }
    @PostMapping("/{accountId}/deposit")
    public ResponseEntity<BankAccountResponse> deposit(
            @PathVariable Long accountId,
            @Valid @RequestBody DepositRequest request){

        BankAccountResponse response=
                bankAccountService.deposit(accountId, request);

        return ResponseEntity.ok(response);
    }


}
