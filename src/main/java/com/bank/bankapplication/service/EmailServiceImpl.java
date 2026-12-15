
package com.bank.bankapplication.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void sendLoginSuccessEmail(String toEmail) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("Login Successful - BankApplication");

        message.setText(
                "Hello,\n\n" +
                        "Your BankApplication account was logged in successfully.\n\n" +
                        "If this was not you, please contact the bank support team.\n\n" +
                        "Thank you,\n" +
                        "BankApplication Team"
        );

        mailSender.send(message);
    }

    @Override
    public void sendDepositSuccessEmail(
            String toEmail,
            String accountNumber,
            String amount,
            String balance,
            String transactionDate){

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("Deposit Successful - BankApplication");

        message.setText(
                "Dear Customer,\n\n" +
                        "Your deposit has been completed successfully.\n\n" +
                        "Account Number: " + accountNumber + "\n" +
                        "Amount Deposited: Rs. " + amount + "\n" +
                        "Available Balance: Rs. " + balance + "\n" +
                        "Transaction Date: " + transactionDate + "\n\n" +
                        "Transaction Status: SUCCESSFUL\n\n" +
                        "Thank you for banking with us.\n\n" +
                        "Regards,\n" +
                        "BankApplication Team"
        );

        mailSender.send(message);
    }

}
