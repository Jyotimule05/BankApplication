package com.bank.bankapplication.repository;

import com.bank.bankapplication.entity.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {

    boolean existsByAccountNumber(String accountNumber);

    Optional<BankAccount> findByAccountNumber(String accountNumber);

    List<BankAccount> findByUser_Email(String email);

    Optional<BankAccount> findByIdAndUser_Email(Long id, String email);
}
