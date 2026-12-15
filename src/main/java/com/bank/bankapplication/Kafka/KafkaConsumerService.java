package com.bank.bankapplication.Kafka;

import com.bank.bankapplication.entity.BankAccount;
import com.bank.bankapplication.repository.BankAccountRepository;
import com.bank.bankapplication.service.EmailService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static org.hibernate.boot.model.source.internal.hbm.Helper.getValue;

@Service
public class KafkaConsumerService {

    private final BankAccountRepository bankAccountRepository;
    private final EmailService emailService;

    public  KafkaConsumerService(
            BankAccountRepository bankAccountRepository,
            EmailService emailService){

        this.bankAccountRepository = bankAccountRepository;
        this.emailService = emailService;
    }

    @KafkaListener(topics = "bank-events", groupId = "bank-group")
    public void receiveMessage(String message){

        System.out.println("Message received:" + message);

        try{

            String accountNumber = getValue(message, "Account Number");
            String amount = getValue(message, "Amount");
            String balance = getValue(message, "Balance");
            String date = getValue(message, "Date");

            Optional<BankAccount> accountOptional =
                    bankAccountRepository.findByAccountNumber(accountNumber);

            if (accountOptional.isPresent()){
                BankAccount account = accountOptional.get();

                String customerEmail = account.getUser().getEmail();

                emailService.sendDepositSuccessEmail(
                        customerEmail,
                        accountNumber,
                        amount,
                        balance,
                        date
                );

                System.out.println("Deposit configuration email sent!");
            } else {
                System.out.println("Bank account not found!");
            }
        }catch (Exception e){
            System.out.println("Email sending failed:  " + e.getMessage());
        }
    }

    private String getValue(String message, String key){

        String[] parts = message.split("\\s*\\|\\s*");

        for(String part : parts){

            if(part.startsWith(key + ":")){
                return part.substring(key.length() + 1).trim();
            }
        }

        throw new IllegalArgumentException(key + "not found in message");
    }

}
