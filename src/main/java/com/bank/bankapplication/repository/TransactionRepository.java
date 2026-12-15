
package com.bank.bankapplication.repository;

import com.bank.bankapplication.entity.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository
        extends JpaRepository<TransactionEntity, Long> {

    List<TransactionEntity>
    findByAccount_User_EmailOrderByTransactionDateDesc(String email);

}
