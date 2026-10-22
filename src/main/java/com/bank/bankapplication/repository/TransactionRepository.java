
package com.bank.bankapplication.repository;

import com.bank.bankapplication.entity.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository
        extends JpaRepository<TransactionEntity, Long> {

}
