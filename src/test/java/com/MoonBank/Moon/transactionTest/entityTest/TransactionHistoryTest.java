package com.MoonBank.Moon.transactionTest.entityTest;

import com.MoonBank.Moon.transaction.entity.TransactionHistory;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class TransactionHistoryTest {

    @Test
    void prePersist() {
        TransactionHistory history = new TransactionHistory();
        history.prePersist();
        assertEquals(LocalDate.now(), history.getDate());
        assertNotNull(history.getTime());
    }
}