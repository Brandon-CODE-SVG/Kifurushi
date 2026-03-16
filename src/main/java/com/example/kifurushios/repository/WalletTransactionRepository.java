package com.example.kifurushios.repository;

import com.example.kifurushios.entity.WalletTransaction;
import jakarta.transaction.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WalletTransactionRepository  extends JpaRepository<WalletTransaction, Long> {
    List<WalletTransaction> findByAgentId(long agentId);

    List<WalletTransaction> findByAgentIdOrderByTimestampDesc(long id);

    //Fetch all the transactions from newest first
    List<WalletTransaction> findAllByOrderByTimestampDesc();
}
