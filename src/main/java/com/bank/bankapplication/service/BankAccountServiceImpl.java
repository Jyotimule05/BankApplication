
package com.bank.bankapplication.service;

import com.bank.bankapplication.dto.request.CreateAccountRequest;
import com.bank.bankapplication.dto.request.DepositRequest;
import com.bank.bankapplication.dto.response.BankAccountResponse;
import com.bank.bankapplication.entity.BankAccount;
import com.bank.bankapplication.entity.TransactionEntity;
import com.bank.bankapplication.entity.UserEntity;
import com.bank.bankapplication.repository.BankAccountRepository;
import com.bank.bankapplication.repository.TransactionRepository;
import com.bank.bankapplication.repository.UserRepository;
import com.bank.bankapplication.Kafka.DepositEvent;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BankAccountServiceImpl implements BankAccountService {

    private final BankAccountRepository bankAccountRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final ApplicationEventPublisher eventPublisher;

    public BankAccountServiceImpl(
            BankAccountRepository bankAccountRepository,
            UserRepository userRepository,
            TransactionRepository transactionRepository,
            ApplicationEventPublisher eventPublisher) {

        this.bankAccountRepository = bankAccountRepository;
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.eventPublisher = eventPublisher;
    }

    // CREATE BANK ACCOUNT
    @Override
    public BankAccountResponse createAccount(CreateAccountRequest request) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (request.getAccountType() == null ||
                (!request.getAccountType().equals("SAVINGS")
                        && !request.getAccountType().equals("CURRENT"))) {

            throw new IllegalArgumentException(
                    "Account type must be SAVINGS or CURRENT");
        }

        String accountNumber = generateAccountNumber();

        BankAccount account = new BankAccount();

        account.setAccountNumber(accountNumber);
        account.setAccountType(request.getAccountType());
        account.setBalance(request.getInitialDeposit());
        account.setStatus("ACTIVE");
        account.setCreatedAt(LocalDateTime.now());
        account.setUser(user);

        BankAccount savedAccount = bankAccountRepository.save(account);

        return new BankAccountResponse(
                "Bank account created successfully",
                savedAccount.getId(),
                savedAccount.getAccountNumber(),
                savedAccount.getAccountType(),
                savedAccount.getBalance(),
                savedAccount.getStatus(),
                savedAccount.getCreatedAt()
        );
    }

    // GENERATE UNIQUE ACCOUNT NUMBER
    private final java.security.SecureRandom random =
            new java.security.SecureRandom();

    private String generateAccountNumber() {

        String accountNumber;

        do {
            accountNumber = "1000" +
                    (10000000 + random.nextInt(90000000));
        } while (bankAccountRepository
                .existsByAccountNumber(accountNumber));

        return accountNumber;
    }

    // VIEW MY ACCOUNTS
    @Override
    public List<BankAccountResponse> getMyAccounts() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        List<BankAccount> accounts =
                bankAccountRepository.findByUser_Email(email);

        return accounts.stream().map(account -> {

            BankAccountResponse response =
                    new BankAccountResponse();

            response.setAccountId(account.getId());
            response.setAccountNumber(account.getAccountNumber());
            response.setAccountType(account.getAccountType());
            response.setBalance(account.getBalance());
            response.setStatus(account.getStatus());
            response.setCreatedAt(account.getCreatedAt());

            return response;

        }).toList();
    }

    // DEPOSIT MONEY
    @Override
    @Transactional
    public BankAccountResponse deposit(
            Long accountId,
            DepositRequest request) {

        // 1. Get logged-in customer
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {

            throw new AccessDeniedException(
                    "Please log in to deposit money");
        }

        String email = authentication.getName();

        // 2. Find the account
        BankAccount account = bankAccountRepository
                .findById(accountId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Bank account not found"));

        // 3. Check account ownership
        if (account.getUser() == null
                || !email.equalsIgnoreCase(
                account.getUser().getEmail())) {

            throw new AccessDeniedException(
                    "You cannot deposit into another customer's account");
        }

        // 4. Check account status
        if (!"ACTIVE".equalsIgnoreCase(account.getStatus())) {

            throw new IllegalStateException(
                    "Cannot deposit into an inactive account");
        }

        // 5. Validate deposit amount
        if (request == null
                || request.getAmount() == null
                || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Deposit amount must be greater than zero");
        }

        BigDecimal amount = request.getAmount();

        // 6. Increase account balance
        BigDecimal currentBalance = account.getBalance();

        if (currentBalance == null) {
            currentBalance = BigDecimal.ZERO;
        }

        account.setBalance(currentBalance.add(amount));

        // 7. Save updated account
        BankAccount savedAccount =
                bankAccountRepository.save(account);

        // 8. Record transaction details
        LocalDateTime transactionDate = LocalDateTime.now();

        TransactionEntity transaction = new TransactionEntity();

        transaction.setAccount(savedAccount);
        transaction.setAmount(amount);
        transaction.setTransactionType("DEPOSIT");
        transaction.setTransactionDate(transactionDate);

        transactionRepository.save(transaction);

        // 9. Publish deposit event for Kafka
        DepositEvent event = new DepositEvent(
                savedAccount.getId(),
                savedAccount.getAccountNumber(),
                amount,
                savedAccount.getBalance(),
                transactionDate
        );

        eventPublisher.publishEvent(event);

        System.out.println("Deposit event published!");

        // 10. Return updated account details
        return new BankAccountResponse(
                "Money deposited successfully",
                savedAccount.getId(),
                savedAccount.getAccountNumber(),
                savedAccount.getAccountType(),
                savedAccount.getBalance(),
                savedAccount.getStatus(),
                savedAccount.getCreatedAt()
        );
    }
}
