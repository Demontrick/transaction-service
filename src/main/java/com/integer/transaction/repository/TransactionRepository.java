package com.integer.transaction.repository;

import com.integer.transaction.model.Transaction;
import com.integer.transaction.model.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByAccountId(String accountId);

    List<Transaction> findByStatus(TransactionStatus status);
}