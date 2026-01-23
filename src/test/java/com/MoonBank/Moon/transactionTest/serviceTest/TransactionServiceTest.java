package com.MoonBank.Moon.transactionTest.serviceTest;

import com.MoonBank.Moon.account.entity.MoonAc;
import com.MoonBank.Moon.account.repository.MoonAcRepo;
import com.MoonBank.Moon.transaction.dto.AdminInitiateB2B;
import com.MoonBank.Moon.transaction.dto.AmountNeedToBeTransfer;
import com.MoonBank.Moon.transaction.dto.UserInitiateB2B;
import com.MoonBank.Moon.transaction.entity.Operation;
import com.MoonBank.Moon.transaction.entity.TransactionHistory;
import com.MoonBank.Moon.transaction.repository.TransactionRepo;
import com.MoonBank.Moon.transaction.service.TransactionService;
import com.MoonBank.Moon.user.entity.UserInfo;
import com.MoonBank.Moon.user.repository.UserRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {
    @Mock
    TransactionRepo repo;
    @Mock
    MoonAcRepo moonAcRepo;
    @Mock
    UserRepo userRepo;
    @InjectMocks
    TransactionService service;
    UserDetails userDetails;
    TransactionHistory history;
    AmountNeedToBeTransfer account;
    MoonAc ac;
    UserInfo user;

    @BeforeEach
    void setUp() {
        userDetails = UserInfo.builder().email("praveen@gmail.com").password("pra123").build();
        history = TransactionHistory.builder()
                .accountNumber("Moon000000001")
                .amount(5000)
                .operation(Operation.WITHDRAW).build();
        account = AmountNeedToBeTransfer.builder()
                .amount(500).build();
        ac = MoonAc.builder().fullName("praveen")
                .accountNumber("Moon000000002").balance(1000).build();
        user = UserInfo.builder().email("praveen@gmail.com").build();
    }

    @Nested
    @DisplayName("test for allTransactions method")
    class testAllTransactions {
        @DisplayName("Success")
        @Test
        void test_allTransactions_Success() {
            when(repo.findAll()).thenReturn(List.of(history));
            List<TransactionHistory> all = service.allTransactions();
            assertEquals(1, all.size());
            verify(repo).findAll();
        }
    }

    @Nested
    @DisplayName("test for findTransactionById method")
    class testFindTransactionById {
        @DisplayName("Success")
        @Test
        void test_findTransactionById_Success() {
            when(repo.findById(anyInt())).thenReturn(Optional.of(history));
            TransactionHistory history1 = service.findTransactionById(anyInt());
            assertEquals(5000, history1.getAmount());
            verify(repo).findById(anyInt());
        }

        @DisplayName("Success")
        @Test
        void test_findTransactionById_Failure() {
            when(repo.findById(anyInt())).thenReturn(Optional.empty());
            UsernameNotFoundException ex = assertThrows(UsernameNotFoundException.class, () ->
                    service.findTransactionById(anyInt()));
            assertEquals("No transaction present with given id: 0", ex.getMessage());
            verify(repo).findById(anyInt());
        }
    }

    @Nested
    @DisplayName("test for withdrawMoney method")
    class testWithdrawMoney {
        @DisplayName("Success")
        @Test
        void test_withdrawMoney_Success() {
            ac.setTransactionHistories(new ArrayList<>());
            user.setMoonAc(ac);
            when(userRepo.findByEmail(userDetails.getUsername())).thenReturn(Optional.of(user));
            when(moonAcRepo.save(any(MoonAc.class))).thenReturn(ac);
            MoonAc ac1 = service.withdrawMoney(userDetails, account);
            assertNotNull(ac1.getTransactionHistories());
            verify(userRepo).findByEmail(userDetails.getUsername());
            verify(moonAcRepo).save(ac);
        }

        @DisplayName("Failure-1 log in user has no account")
        @Test
        void test_withdrawMoney_Failure1() {
            when(userRepo.findByEmail(anyString())).thenReturn(Optional.of(user));
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                    service.withdrawMoney(userDetails, account));
            assertEquals("account not found", ex.getReason());
            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(userRepo).findByEmail(anyString());
            verify(moonAcRepo, times(0)).save(any());
        }

        @DisplayName("Failure-2 withdrawn amount exceeds account balance")
        @Test
        void test_withdrawMoney_Failure2() {
            account.setAmount(1500);
            user.setMoonAc(ac);
            when(userRepo.findByEmail(anyString())).thenReturn(Optional.of(user));
            RuntimeException ex = assertThrows(RuntimeException.class, () ->
                    service.withdrawMoney(userDetails, account));
            assertEquals("User has an amount of " + ac.getBalance() + ". you want to withdraw " + account.getAmount() + ".",
                    ex.getMessage());
            verify(userRepo).findByEmail(anyString());
            verify(moonAcRepo, times(0)).save(any());
        }

        @Nested
        @DisplayName("test for depositMoney method")
        class testDepositMoney {
            @DisplayName("Success")
            @Test
            void test_depositMoney_Success(){
                ac.setTransactionHistories(new ArrayList<>());
                user.setMoonAc(ac);
                when(userRepo.findByEmail(userDetails.getUsername())).thenReturn(Optional.of(user));
                when(moonAcRepo.save(any(MoonAc.class))).thenReturn(ac);
                MoonAc ac1 = service.depositMoney(userDetails, account);
                assertNotNull(ac1.getTransactionHistories());
                verify(userRepo).findByEmail(userDetails.getUsername());
                verify(moonAcRepo).save(ac);
            }

            @DisplayName("Failure1")
            @Test
            void test_depositMoney_Failure1(){
                when(userRepo.findByEmail(anyString())).thenReturn(Optional.of(user));
                ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                        service.depositMoney(userDetails, account));
                assertEquals("account not found", ex.getReason());
                assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
                verify(userRepo).findByEmail(anyString());
                verify(moonAcRepo, times(0)).save(any());
            }

            @DisplayName("Failure2")
            @Test
            void test_depositMoney_Failure2(){
                account.setAmount(-1500);
                user.setMoonAc(ac);
                when(userRepo.findByEmail(anyString())).thenReturn(Optional.of(user));
                RuntimeException ex = assertThrows(RuntimeException.class, () ->
                        service.depositMoney(userDetails, account));
                assertEquals("Amount is less than zero, deposit is not possible", ex.getMessage());
                verify(userRepo).findByEmail(anyString());
                verify(moonAcRepo, times(0)).save(any());
            }
        }

        @Nested
        @DisplayName("test for bankToBank method")
        class testBankToBank {
            @DisplayName("Success")
            @Test
            void test_bankToBank_Success(){
                UserInitiateB2B userInitiateB2B = UserInitiateB2B.builder()
                        .amount(100)
                        .accountNumber("Moon000000002").build();
                ac.setTransactionHistories(new ArrayList<>());
                user.setMoonAc(ac);
                MoonAc newAc = new MoonAc();
                UserInfo userInfo = new UserInfo();
                userInfo.setEmail("a@gmail.com");
                MoonAc ac1 = MoonAc.builder().accountNumber("Moon000000002").build();
                ac1.setTransactionHistories(new ArrayList<>());
                newAc.setUserInfo(userInfo);
                userInfo.setMoonAc(ac1);
                newAc.setBalance(150);
                when(userRepo.findByEmail(userDetails.getUsername())).thenReturn(Optional.of(user));
                when(userRepo.findByEmail(userInfo.getEmail())).thenReturn(Optional.of(userInfo));
                when(moonAcRepo.findByAccountNumber(anyString())).thenReturn(Optional.of(newAc));
                when(moonAcRepo.save(any(MoonAc.class))).thenReturn(ac);
                String result = service.bankToBank(userDetails, userInitiateB2B);
                assertNotNull(result);
                verify(userRepo, times(3)).findByEmail(anyString());
                verify(moonAcRepo).findByAccountNumber(anyString());
                verify(moonAcRepo, times(2)).save(any(MoonAc.class));
            }

            @DisplayName("Failure no account found with the given account number")
            @Test
            void test_bankToBank_Failure(){
                UserInitiateB2B userInitiateB2B = UserInitiateB2B.builder()
                        .amount(100)
                        .accountNumber("Moon000000002").build();
               // user.setMoonAc(ac);
                when(userRepo.findByEmail(anyString())).thenReturn(Optional.of(user));
                when(moonAcRepo.findByAccountNumber(anyString())).thenReturn(Optional.empty());
                UsernameNotFoundException ex = assertThrows(UsernameNotFoundException.class, () ->
                        service.bankToBank(userDetails, userInitiateB2B));
                assertEquals("No account present with account number: " + userInitiateB2B.getAccountNumber(), ex.getMessage());
                verify(userRepo).findByEmail(anyString());
                verify(moonAcRepo, times(0)).save(any());
            }
        }
    }

    @Nested
    @DisplayName("test for bankToBankAdmin method")
    class testBankToBankAdmin {
        @DisplayName("Success")
        @Test
        void test_bankToBankAdmin_Success(){
            AdminInitiateB2B adminInitiateB2B = AdminInitiateB2B.builder()
                    .amount(100)
                    .acNumber1("Moon000000002")
                    .acNumber2("Moon000000003").build();
            ac.setUserInfo(user);
            ac.setTransactionHistories(new ArrayList<>());
            user.setMoonAc(ac);
            MoonAc ac1 = MoonAc.builder()
                    .accountNumber("Moon000000003").balance(2500).build();
            UserInfo userInfo = UserInfo.builder().email("a@gmail.com").build();
            ac1.setUserInfo(userInfo);
            ac1.setTransactionHistories(new ArrayList<>());
            userInfo.setMoonAc(ac1);
            when(moonAcRepo.findByAccountNumber(adminInitiateB2B.getAcNumber1())).thenReturn(Optional.of(ac));
            when(moonAcRepo.findByAccountNumber(adminInitiateB2B.getAcNumber2())).thenReturn(Optional.of(ac1));
            when(userRepo.findByEmail(user.getUsername())).thenReturn(Optional.of(user));
            when(userRepo.findByEmail(userInfo.getEmail())).thenReturn(Optional.of(userInfo));
            String result = service.bankToBankAdmin(adminInitiateB2B);
            assertEquals("Amount " + adminInitiateB2B.getAmount() + " debited from " + ac.getAccountNumber() + " new amount: " + ac.getBalance()
                    + ". \nAmount " + adminInitiateB2B.getAmount() + " credited to " + ac1.getAccountNumber() + " new amount: " + ac1.getBalance(), result);
            //verify(moonAcRepo, times())
        }

        @DisplayName("Failure-1 account not found with first account number")
        @Test
        void test_bankToBankAdmin_Failure(){
            AdminInitiateB2B adminInitiateB2B = AdminInitiateB2B.builder()
                    .amount(100)
                    .acNumber1("Moon000000002")
                    .acNumber2("Moon000000003").build();
            when(moonAcRepo.findByAccountNumber(adminInitiateB2B.getAcNumber1())).thenReturn(Optional.empty());
            UsernameNotFoundException ex = assertThrows(UsernameNotFoundException.class, () ->
                    service.bankToBankAdmin(adminInitiateB2B));
            assertEquals("No account found with account Number " + adminInitiateB2B.getAcNumber1(), ex.getMessage());
            verify(moonAcRepo).findByAccountNumber(adminInitiateB2B.getAcNumber1());
        }

        @DisplayName("Failure-1 account not found with second account number")
        @Test
        void test_bankToBankAdmin_Failure2(){
            AdminInitiateB2B adminInitiateB2B = AdminInitiateB2B.builder()
                    .amount(100)
                    .acNumber1("Moon000000002")
                    .acNumber2("Moon000000003").build();
            when(moonAcRepo.findByAccountNumber(adminInitiateB2B.getAcNumber1())).thenReturn(Optional.of(ac));
            when(moonAcRepo.findByAccountNumber(adminInitiateB2B.getAcNumber2())).thenReturn(Optional.empty());
            UsernameNotFoundException ex = assertThrows(UsernameNotFoundException.class, () ->
                    service.bankToBankAdmin(adminInitiateB2B));
            assertEquals("No account found with account Number " + adminInitiateB2B.getAcNumber2(), ex.getMessage());
            verify(moonAcRepo, times(2)).findByAccountNumber(anyString());
        }
    }

}