
package com.bank.bankapplication.service;

public interface EmailService {

    void sendLoginSuccessEmail(String toEmail);

    void sendDepositSuccessEmail(
            String toEmail,
            String accountNumber,
            String amount,
            String balance,
            String transactionDate
    );

}
