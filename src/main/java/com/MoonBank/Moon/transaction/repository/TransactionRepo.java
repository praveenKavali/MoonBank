package com.MoonBank.Moon.transaction.repository;

import com.MoonBank.Moon.transaction.entity.TransactionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionRepo extends JpaRepository<TransactionHistory, Integer> {
}
