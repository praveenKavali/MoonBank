package com.MoonBank.Moon.transactionTest.controllerTest;

import com.MoonBank.Moon.account.entity.MoonAc;
import com.MoonBank.Moon.security.service.JwtService;
import com.MoonBank.Moon.transaction.controller.TransactionController;
import com.MoonBank.Moon.transaction.dto.AdminInitiateB2B;
import com.MoonBank.Moon.transaction.dto.AmountNeedToBeTransfer;
import com.MoonBank.Moon.transaction.dto.UserInitiateB2B;
import com.MoonBank.Moon.transaction.entity.TransactionHistory;
import com.MoonBank.Moon.transaction.service.TransactionService;
import com.MoonBank.Moon.user.entity.UserInfo;
import com.MoonBank.Moon.user.service.MyUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
@AutoConfigureMockMvc(addFilters = false)
class TransactionControllerTest {
    @Autowired
    MockMvc mockMvc;
    @MockitoBean
    TransactionService service;
    @MockitoBean
    JwtService jwtService;
    @MockitoBean
    MyUserDetails myUserDetails;
    TransactionHistory history;
    AmountNeedToBeTransfer amount;
    UserDetails userDetails;
    MoonAc ac;

    @BeforeEach
    void setUp(){
        history = TransactionHistory.builder()
                .amount(5000).build();
        amount = new AmountNeedToBeTransfer(50);
        userDetails = UserInfo.builder().email("praveen@gmail.com").build();
        ac = MoonAc.builder()
                .fullName("praveen").build();
    }

    @Test
    @DisplayName("test for getAllTransactions method")
    @WithMockUser(roles = "ADMIN")
    void test_getAllTransactions() throws Exception {
        when(service.allTransactions()).thenReturn(List.of(history));
        mockMvc.perform(get("/moonbank/transaction/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1));
        verify(service).allTransactions();
    }

    @Test
    @DisplayName("test for getTransactionById method")
    void  test_getTransactionById() throws Exception {
        when(service.findTransactionById(1)).thenReturn(history);
        mockMvc.perform(get("/moonbank/transaction/{id}", 1))
                .andExpect(status().isFound())
                .andExpect(jsonPath("$.amount").value(5000));
        verify(service).findTransactionById(1);
    }

    @Test
    @DisplayName("test for withdrawMoney method")
    void test_withdrawMoney() throws Exception {
        when(service.withdrawMoney(any(), any(AmountNeedToBeTransfer.class))).thenReturn(ac);
        mockMvc.perform(post("/moonbank/transaction/withdraw")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(amount)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("praveen"));
        verify(service).withdrawMoney(any(), any(AmountNeedToBeTransfer.class));
    }

    @Test
    @DisplayName("test for depositMoney method")
    void test_depositMoney() throws Exception {
        when(service.depositMoney(any(), any(AmountNeedToBeTransfer.class))).thenReturn(ac);
        mockMvc.perform(post("/moonbank/transaction/deposit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(amount)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("praveen"));
        verify(service).depositMoney(any(), any(AmountNeedToBeTransfer.class));
    }

    @Test
    @DisplayName("test for b2B method")
    void test_b2B() throws Exception {
        UserInitiateB2B user = UserInitiateB2B.builder().amount(10).build();
        String result = "Success fully transformed";
        when(service.bankToBank(any(), any(UserInitiateB2B.class))).thenReturn(result);
        mockMvc.perform(post("/moonbank/transaction/B2B")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(user)))
                .andExpect(status().isOk())
                .andExpect(content().string(result));
        verify(service).bankToBank(any(), any(UserInitiateB2B.class));
    }

    @Test
    @DisplayName("test for b2BInitiatedByAdmin method")
    void test_b2BInitiatedByAdmin() throws Exception {
        AdminInitiateB2B admin = AdminInitiateB2B.builder().amount(500).build();
        String result = "Success fully transformed";
        when(service.bankToBankAdmin(any(AdminInitiateB2B.class))).thenReturn(result);
        mockMvc.perform(post("/moonbank/transaction/B2B/admin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(admin)))
                .andExpect(status().isOk())
                .andExpect(content().string(result));
        verify(service).bankToBankAdmin(any(AdminInitiateB2B.class));
    }
}