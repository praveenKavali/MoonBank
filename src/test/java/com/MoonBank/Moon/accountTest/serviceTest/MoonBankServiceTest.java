package com.MoonBank.Moon.accountTest.serviceTest;

import com.MoonBank.Moon.account.dto.AccountRequest;
import com.MoonBank.Moon.account.entity.MoonAc;
import com.MoonBank.Moon.account.mapper.MapperDto;
import com.MoonBank.Moon.account.repository.MoonAcRepo;
import com.MoonBank.Moon.account.service.MoonBankService;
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

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class MoonBankServiceTest {
    @Mock
    MoonAcRepo repo;
    @Mock
    UserRepo userRepo;
    @InjectMocks
    MoonBankService service;
    MoonAc ac;
    UserDetails userDetails;
    UserInfo user;
    AccountRequest request;

    @BeforeEach
    void setUp() {
        ac = MoonAc.builder()
                .fullName("praveen kavali")
                .balance(1500)
                .accountNumber("MOON123")
                .DOB(LocalDate.parse("2004-04-13"))
                .address("house no :13, vidya apartment, Nellore, AndhraPradesh, India")
                .governmentID("567abc")
                .build();
        userDetails = UserInfo.builder()
                .email("praveen@gmail.com")
                .password("pra123")
                .build();
        user = UserInfo.builder()
                .email("praveen@gmail.com")
                .password("pra123")
                .moonAc(ac)
                .build();
        request = AccountRequest.builder()
                .fullName("praveenK")
                .DOB(LocalDate.of(2004, 07, 05))
                .balance(1500)
                .address("house no :13, vidya apartment, Nellore, AndhraPradesh, India")
                .governmentID("9787985")
                .build();
    }

    @Nested
    @DisplayName("tests for getAllAccounts method")
    class testGetAllAccounts {
        @DisplayName("Success")
        @Test
        void test_GetAllAccounts_Success(){
            when(repo.findAll()).thenReturn(List.of(ac));
            List<MoonAc> accounts = service.getAllAccounts();
            assertEquals(1, accounts.size());
            verify(repo).findAll();
        }

        @DisplayName("Failure")
        @Test
        void test_GetAllAccounts_Failure(){
            when(repo.findAll()).thenReturn(List.of());
            List<MoonAc> accounts = service.getAllAccounts();
            assertNotNull(accounts);
            verify(repo).findAll();
        }
    }

    @Nested
    @DisplayName("tests for findAccountById method")
    class testFindAccountById {
        @DisplayName("Success")
        @Test
        void testFindAccountById_Success(){
            when(repo.findById(anyInt())).thenReturn(Optional.of(ac));
            MoonAc ac1 = service.findAccountById(anyInt());
            assertEquals("praveen kavali", ac1.getFullName());
            assertEquals(LocalDate.parse("2004-04-13"), ac1.getDOB());
            verify(repo).findById(anyInt());
        }

        @DisplayName("Failure")
        @Test
        void testFindAccountById_Failure(){
            when(repo.findById(anyInt())).thenReturn(Optional.empty());
            UsernameNotFoundException ex = assertThrows(UsernameNotFoundException.class, () ->
                    service.findAccountById(anyInt()));
            assertEquals("No account found with id: 0", ex.getMessage());
            verify(repo).findById(anyInt());
        }
    }

    @Nested
    @DisplayName("tests for findAccountByAcNumber method")
    class testFindAccountByAcNumber {
        @Test
        @DisplayName("Success")
        void test_findAccountByAcNumber_Success(){
            when(repo.findByAccountNumber(anyString())).thenReturn(Optional.of(ac));
            MoonAc ac1 = service.findAccountByAcNumber(anyString());
            assertEquals("MOON123", ac1.getAccountNumber());
            verify(repo).findByAccountNumber(anyString());
        }

        @Test
        @DisplayName("Failure")
        void test_findAccountByAcNumber_Failure(){
            when(repo.findByAccountNumber("MOON123")).thenReturn(Optional.empty());
            UsernameNotFoundException ex = assertThrows(UsernameNotFoundException.class, () ->
                    service.findAccountByAcNumber("MOON123"));
            assertEquals("No account found with account number: MOON123", ex.getMessage());
            verify(repo).findByAccountNumber("MOON123");
        }
    }

    @Nested
    @DisplayName("tests for createAccount method")
    class testCreateAccount {
        @DisplayName("Success")
        @Test
        void test_createAccount_Success(){
            when(repo.count()).thenReturn(1L);
            when(repo.findByGovernmentID(request.getGovernmentID())).thenReturn(null);
            when(userRepo.findByEmail("praveen@gmail.com")).thenReturn(Optional.of(user));
            when(userRepo.save(any(UserInfo.class))).thenReturn(user);
            MoonAc ac1 = service.createAccount(userDetails, request);
            assertNotNull(ac1);
            //assertEquals(user, ac1.getUserInfo());
            verify(repo).count();
            verify(repo).findByGovernmentID(request.getGovernmentID());
            verify(userRepo).findByEmail("praveen@gmail.com");
        }

        @DisplayName("Failure-Account already exist")
        @Test
        void test_createAccount_Failure(){
            when(repo.findByGovernmentID(request.getGovernmentID())).thenReturn(ac);
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                    service.createAccount(userDetails, request));
            assertEquals("Account already exists with given Government ID", ex.getReason());
            assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
            verify(repo).findByGovernmentID(request.getGovernmentID());
            verify(repo, times(0)).count();
            verify(userRepo, times(0)).findByEmail(anyString());
            verify(userRepo, times(0)).save(any());
        }

        @DisplayName("Failure- authentication failue(no user present with your login)")
        @Test
        void test_createAccount_Failure1(){
            when(repo.findByGovernmentID(request.getGovernmentID())).thenReturn(null);
            when(userRepo.findByEmail(anyString())).thenReturn(Optional.empty());
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                    service.createAccount(userDetails, request));
            assertEquals("User not found", ex.getReason());
            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(repo).findByGovernmentID(request.getGovernmentID());
            verify(repo, times(0)).count();
            verify(userRepo).findByEmail(anyString());
            verify(userRepo, times(0)).save(any());
        }
    }

    @Nested
    @DisplayName("tests for updateAccountDetails")
    class testUpdateAccountDetails {
        @DisplayName("Success")
        @Test
        void test_updateAccountDetails_Success(){
            AccountRequest request1 = AccountRequest.builder()
                    .fullName("kavali")
                    .DOB(null)
                    .balance(10).build();
            user.setMoonAc(ac);
            MoonAc ac1 = MapperDto.convertToAC(request1);
            when(userRepo.findByEmail("praveen@gmail.com")).thenReturn(Optional.of(user));
            when(repo.save(any())).thenReturn(ac1);
            MoonAc ac2 = service.updateAccountDetails(userDetails, request1);
            assertEquals("kavali", ac2.getFullName());
            assertNotNull(ac2);
            verify(userRepo).findByEmail("praveen@gmail.com");
            verify(repo).save(any());
        }

        @DisplayName("Failure-no user present with current login details")
        @Test
        void test_updateAccountDetails_Failure(){
            when(userRepo.findByEmail(anyString())).thenReturn(Optional.empty());
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                    service.updateAccountDetails(userDetails, request));
            assertEquals("User not found", ex.getReason());
            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(userRepo).findByEmail(anyString());
            verify(repo, times(0)).save(any());
        }

        @DisplayName("Failure-no account present to update")
        @Test
        void test_updateAccountDetails_Failure1(){
            user.setMoonAc(null);
            when(userRepo.findByEmail(anyString())).thenReturn(Optional.of(user));
            UsernameNotFoundException ex = assertThrows(UsernameNotFoundException.class, () ->
                    service.updateAccountDetails(userDetails, request));
            assertEquals("No user account found to update the details.", ex.getMessage());
            verify(userRepo).findByEmail(anyString());
            verify(repo, times(0)).save(any());
        }
    }

    @Nested
    @DisplayName("test for copyNonNullProperties method")
    class testCopyNonNullProperties {
        @DisplayName("Success")
        @Test
        void test_copyNonNullProperties_Success(){
            AccountRequest request1 = AccountRequest.builder()
                    .fullName("kavali")
                    .DOB(null)
                    .balance(10).build();
            MoonBankService.copyNonNullProperties(request1, request);
            assertEquals("kavali", request.getFullName());
            assertEquals(10, request.getBalance());
            assertNotNull(request.getDOB());
            assertEquals("house no :13, vidya apartment, Nellore, AndhraPradesh, India", request.getAddress());
        }

        @DisplayName("Success")
        @Test
        void test_copyNonNullProperties_Failure(){
            assertThrows(RuntimeException.class, () -> MoonBankService.copyNonNullProperties(null, request));
        }
    }

    @Nested
    @DisplayName("test for getBankAccountDetails method")
    class testGetBankAccountDetails {
        @DisplayName("Success")
        @Test
        void test_getBankAccountDetails_Success(){
            when(userRepo.findByEmail(anyString())).thenReturn(Optional.of(user));
            String result = service.getBankAccountDetails(userDetails);
            assertEquals("Account Holder name: " + ac.getFullName()
                    + "\nDate of birth:" + ac.getDOB()
                    + "\nAccount Number: " + ac.getAccountNumber()
                    + "\nAccount Balance: " + ac.getBalance()
                    + "\nAddress: " + ac.getAddress()
                    + "\nCreated At: " + ac.getAccountCreatedDate(), result);
            verify(userRepo).findByEmail(anyString());
        }

        @DisplayName("Failure")
        @Test
        void test_getBankAccountDetails_Failure(){
            when(userRepo.findByEmail(anyString())).thenReturn(Optional.empty());
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                    service.getBankAccountDetails(userDetails));
            assertEquals("User not found", ex.getReason());
            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(userRepo).findByEmail(anyString());
        }
    }
}