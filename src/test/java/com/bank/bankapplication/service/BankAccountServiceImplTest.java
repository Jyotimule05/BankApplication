
package com.bank.bankapplication.service;

import com.bank.bankapplication.dto.request.CreateAccountRequest;
import com.bank.bankapplication.dto.response.BankAccountResponse;
import com.bank.bankapplication.entity.BankAccount;
import com.bank.bankapplication.entity.UserEntity;
import com.bank.bankapplication.repository.BankAccountRepository;
import com.bank.bankapplication.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication
        .UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BankAccountServiceImplTest {

    @Mock
    private BankAccountRepository bankAccountRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private BankAccountServiceImpl bankAccountService;

    private CreateAccountRequest request;
    private UserEntity user;

    @BeforeEach
    void setUp() {

        request = new CreateAccountRequest();
        request.setAccountType("SAVINGS");
        request.setInitialDeposit(new BigDecimal("1000.00"));

        user = new UserEntity();
        user.setId(1L);
        user.setEmail("jyoti@gmail.com");

        // Simulate logged-in customer
        var authentication =
                new UsernamePasswordAuthenticationToken(
                        "jyoti@gmail.com",
                        null
                );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);
    }

    // Test 1: Successful account creation
    @Test
    void testCreateAccountSuccess() {

        when(userRepository.findByEmail("jyoti@gmail.com"))
                .thenReturn(Optional.of(user));

        when(bankAccountRepository.existsByAccountNumber(anyString()))
                .thenReturn(false);

        when(bankAccountRepository.save(any(BankAccount.class)))
                .thenAnswer(invocation -> {
                    BankAccount account = invocation.getArgument(0);
                    account.setId(1L);
                    return account;
                });

        BankAccountResponse response =
                bankAccountService.createAccount(request);

        assertNotNull(response);

        verify(userRepository).findByEmail("jyoti@gmail.com");
        verify(bankAccountRepository).save(any(BankAccount.class));
    }

    // Test 2: User not found
    @Test
    void testCreateAccountUserNotFound() {

        when(userRepository.findByEmail("jyoti@gmail.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> bankAccountService.createAccount(request)
        );

        verify(bankAccountRepository, never())
                .save(any(BankAccount.class));
    }

    // Test 3: Invalid account type
    @Test
    void testCreateAccountWithInvalidAccountType() {

        request.setAccountType("FIXED");

        when(userRepository.findByEmail("jyoti@gmail.com"))
                .thenReturn(Optional.of(user));

        assertThrows(
                IllegalArgumentException.class,
                () -> bankAccountService.createAccount(request)
        );

        verify(bankAccountRepository, never())
                .save(any(BankAccount.class));
    }

    // Test 4: Account is linked to logged-in user
    @Test
    void testAccountLinkedToLoggedInUser() {

        when(userRepository.findByEmail("jyoti@gmail.com"))
                .thenReturn(Optional.of(user));

        when(bankAccountRepository.existsByAccountNumber(anyString()))
                .thenReturn(false);

        when(bankAccountRepository.save(any(BankAccount.class)))
                .thenAnswer(invocation -> {
                    BankAccount account = invocation.getArgument(0);
                    account.setId(1L);
                    return account;
                });

        bankAccountService.createAccount(request);

        verify(bankAccountRepository).save(argThat(account ->
                account.getUser() != null
                        && account.getUser().getId().equals(1L)
        ));
    }

    // Test 5: Duplicate account number is detected
    @Test
    void testGenerateNewAccountNumberWhenDuplicateExists() {

        when(userRepository.findByEmail("jyoti@gmail.com"))
                .thenReturn(Optional.of(user));

        when(bankAccountRepository.existsByAccountNumber(anyString()))
                .thenReturn(true, false);

        when(bankAccountRepository.save(any(BankAccount.class)))
                .thenAnswer(invocation -> {
                    BankAccount account = invocation.getArgument(0);
                    account.setId(1L);
                    return account;
                });

        BankAccountResponse response =
                bankAccountService.createAccount(request);

        assertNotNull(response);

        verify(bankAccountRepository, times(2))
                .existsByAccountNumber(anyString());

        verify(bankAccountRepository).save(any(BankAccount.class));
    }
}
