package com.MoonBank.Moon.scheduleTest;

import com.MoonBank.Moon.account.entity.MoonAc;
import com.MoonBank.Moon.account.repository.MoonAcRepo;
import com.MoonBank.Moon.schedule.InterestSchedular;
import com.MoonBank.Moon.transaction.entity.TransactionHistory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InterestSchedularTest {
    @Mock
    MoonAcRepo repo;
    @InjectMocks
    InterestSchedular schedular;

    @Nested
    @DisplayName("test for calculateInterest method")
    class testCalculateInterest {
        @DisplayName("Success")
        @Test
        void test_calculateInterest(){
            MoonAc ac = MoonAc.builder().balance(13000).build();
            double interest = ac.getBalance() * 0.025;
            TransactionHistory history = TransactionHistory.builder()
                    .amount(interest).build();
            List<TransactionHistory> histories = new ArrayList<>();
            histories.add(history);
            ac.setTransactionHistories(histories);
            when(repo.findAll()).thenReturn(List.of(ac));
            schedular.calculateInterest();
            assertEquals(13000 + interest, ac.getBalance());
            assertEquals(interest, ac.getTransactionHistories().getFirst().getAmount());
            verify(repo).save(any(MoonAc.class));
        }

        @DisplayName("Failure - No Interest Applied for balance less than 1000")
        @Test
        void test_calculateInterest_failure_noInterest(){
            MoonAc ac = MoonAc.builder().balance(9999).build();
            ac.setTransactionHistories(new ArrayList<>());
            when(repo.findAll()).thenReturn(List.of(ac));
            schedular.calculateInterest();
            assertEquals(9999, ac.getBalance());
            verify(repo, times(0)).save(any(MoonAc.class));
        }
    }
}