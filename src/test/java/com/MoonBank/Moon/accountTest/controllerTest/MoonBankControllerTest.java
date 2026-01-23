package com.MoonBank.Moon.accountTest.controllerTest;

import com.MoonBank.Moon.account.controller.MoonBankController;
import com.MoonBank.Moon.account.dto.AccountRequest;
import com.MoonBank.Moon.account.entity.MoonAc;
import com.MoonBank.Moon.account.service.MoonBankService;
import com.MoonBank.Moon.security.service.JwtService;
import com.MoonBank.Moon.user.entity.UserInfo;
import com.MoonBank.Moon.user.service.MyUserDetails;
import org.junit.jupiter.api.BeforeEach;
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

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(MoonBankController.class)
@AutoConfigureMockMvc(addFilters = false)
class MoonBankControllerTest {
    @Autowired
    MockMvc mockMvc;
    @MockitoBean
    MoonBankService service;
    @MockitoBean
    JwtService jwtService;
    @MockitoBean
    MyUserDetails myUserDetails;
    UserDetails userDetails;
    AccountRequest request;
    MoonAc ac;

    @BeforeEach
    void setUp(){
        ac = MoonAc.builder()
                .fullName("praveen")
                .DOB(LocalDate.of(2004,04,13))
                .balance(2000)
                .governmentID("ABC123")
                .accountNumber("MOON000000002")
                .address("Kanuparthipadu").build();
        userDetails = UserInfo.builder()
                .email("praveen@gmail.com")
                .password("pra123")
                .moonAc(ac).build();
        request = AccountRequest.builder()
                .fullName("praveen")
                .DOB(LocalDate.of(2004,04,13))
                .balance(2000)
                .governmentID("ABC123")
                .address("Kanuparthipadu").build();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void test_getAllAccounts() throws Exception {
        when(service.getAllAccounts()).thenReturn(List.of(ac));
        mockMvc.perform(get("/moonbank/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1));
        verify(service).getAllAccounts();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void test_getAccountById() throws Exception {
        when(service.findAccountById(1)).thenReturn(ac);
        mockMvc.perform(get("/moonbank/account/id/{id}", 1))
                .andExpect(status().isFound())
                .andExpect(jsonPath("$.governmentID").value("ABC123"));
        verify(service).findAccountById(1);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void  test_getAccountByNum() throws Exception {
        when(service.findAccountByAcNumber("MOON000000002")).thenReturn(ac);
        mockMvc.perform(get("/moonbank/account/num/{acNum}", "MOON000000002"))
                .andExpect(status().isFound())
                .andExpect(jsonPath("$.DOB").value("2004-04-13"));
        verify(service).findAccountByAcNumber("MOON000000002");
    }

    @Test
    void test_createAccount() throws Exception {
        when(service.createAccount(any(), any(AccountRequest.class))).thenReturn(ac);
        mockMvc.perform(post("/moonbank/createAccount")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.address").value("Kanuparthipadu"));
        verify(service).createAccount(any(), any(AccountRequest.class));
    }

    @Test
    void test_updateAccount() throws Exception {
        AccountRequest request1 = AccountRequest.builder().fullName("kavali").build();
        ac.setFullName("kavali");
        when(service.updateAccountDetails(any(), any(AccountRequest.class))).thenReturn(ac);
        mockMvc.perform(put("/moonbank/updateAccount")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(request1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("kavali"));
        verify(service).updateAccountDetails(any(), any(AccountRequest.class));
    }

    @Test
    void test_getAccountDetails() throws Exception {
        String result = "Address: Kanuparthipadu";
        when(service.getBankAccountDetails(any())).thenReturn(result);
        mockMvc.perform(get("/moonbank/accountDetails"))
                .andExpect(status().isOk())
                .andExpect(content().string(result));
    }
}