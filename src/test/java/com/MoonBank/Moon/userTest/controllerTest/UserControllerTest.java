package com.MoonBank.Moon.userTest.controllerTest;

import com.MoonBank.Moon.security.service.JwtService;
import com.MoonBank.Moon.user.controller.UserController;
import com.MoonBank.Moon.user.dto.UserInfoRequest;
import com.MoonBank.Moon.user.dto.UserInfoResponse;
import com.MoonBank.Moon.user.entity.Roles;
import com.MoonBank.Moon.user.mapper.Mapper;
import com.MoonBank.Moon.user.service.MyUserDetails;
import com.MoonBank.Moon.user.service.UserService;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration test for {@link UserController}.
 * <p>
 * This class uses {@code MockMvc} to perform web layer testing without starting full HTTP server.
 * It focuses on validation
 * <ul>
 *     <li>HTTP request mapping (PathVariable and RequestParam</li>
 *     <li>Tests status codes</li>
 *     <li>Integration with the service layer via mocks</li>
 * </ul>*/
@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {
    @Autowired
    MockMvc mockMvc;
    @MockitoBean
    UserService service;
    @MockitoBean
    JwtService jwtService;
    @MockitoBean
    MyUserDetails myUserDetails;
    UserInfoResponse response;
    UserInfoRequest userInfoRequest;

    @BeforeEach
    void setUp() {
        userInfoRequest = UserInfoRequest.builder()
                .email("praveen@gamil.com")
                .password("pra123")
                .role(Roles.USER).build();
        response = UserInfoResponse.builder()
                .id(1)
                .email("praveen@gmail.com")
                .role(Roles.USER)
                .build();
    }

    /**
     * Test for getAllUsers method
     * <p>
     * Here I test three cases
     * Note: this method can be only accessible for ROLE_ADMIN
     * <ul>
     *     <li>case -1: Success means we get the all users from database</li>
     *     <li>case -2: Failure means when there is no users present in database</li>
     * </ul>
     */
    @Nested
    @DisplayName("Test for getAllUsers method")
    class testGetAllUsers {
        /**
         * Here we are testing controller class working
         * In order to test we build simple mocks for them
         * first we use perform - which api you want to test
         * and expect - what do you expect from that api
         */
        @DisplayName("Success")
        @Test
        @WithMockUser(roles = "ADMIN")
        void test_getAllUsers_Success() throws Exception {
            when(service.findAllUsers()).thenReturn(List.of(response));

            mockMvc.perform(get("/moonbank/user/all"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$[0].id").value(1))
                    .andExpect(jsonPath("$.length()").value(1));

            verify(service).findAllUsers();
        }

        @DisplayName("Failure - No users found")
        @Test
        @WithMockUser(roles = "ADMIN")
        void test_getAllUsers_NoUsersFound() throws Exception {
            when(service.findAllUsers()).thenReturn(List.of());
            mockMvc.perform(get("/moonbank/user/all"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));
            verify(service).findAllUsers();
        }
    }

    @Nested
    @DisplayName("Test for getUserByEmail method")
    class testGetUserByEmail {
        @DisplayName("Success")
        @Test
        void testGetUserByEmail_Success() throws Exception {
            String email = "praveen@gmail.com";
            when(service.findUserByEmail(email)).thenReturn(response);

            mockMvc.perform(get("/moonbank/user/{email}", email))
                    .andExpect(status().isFound())
                    .andExpect(jsonPath("$.email").value(email));
            verify(service).findUserByEmail(email);
        }
    }


    @DisplayName("Test for registerUser method")
    @Test
    void testGetUserByEmail_Success() throws Exception {
        when(service.saveUser(Mapper.convertToEntity(userInfoRequest))).thenReturn(response);

        mockMvc.perform(post("/moonbank/user/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(userInfoRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("praveen@gmail.com"));
        verify(service).saveUser(Mapper.convertToEntity(userInfoRequest));
    }

    @DisplayName("Test for registerAdmin method")
    @Test
    void testRegisterAdmin_Success() throws Exception {
        String secret= "MoonBankAdmin123";
        response.setRole(Roles.ADMIN);
        when(service.saveAdminUser(secret, Mapper.convertToEntity(userInfoRequest))).thenReturn(response);

        mockMvc.perform(post("/moonbank/user/register/admin/{key}", secret)
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(userInfoRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value(Matchers.equalToIgnoringCase("ADMIN")));
        verify(service).saveAdminUser(secret, Mapper.convertToEntity(userInfoRequest));
    }

    @DisplayName("Test for updatePassword method")
    @Test
    void testUpdatePassword_Success() throws Exception {
        UserInfoRequest request = UserInfoRequest.builder().email("praveen@gamil.com").password("123231").build();
        when(service.updatePassword(request.getEmail(), request.getPassword())).thenReturn(response);

        mockMvc.perform(put("/moonbank/user/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content (new ObjectMapper().writeValueAsString(request)))
                .andExpect(status().isOk());
        verify(service).updatePassword(request.getEmail(), request.getPassword());
    }

    @DisplayName("Test for deleteUser method")
    @Test
    void testDeleteUser_Success() throws Exception {
        when(service.deleteUserByEmail("praveen@gmail.com")).thenReturn("User with email: praveen@gmail.com has been deleted.");
        mockMvc.perform(delete("/moonbank/user/delete/{email}", "praveen@gmail.com"))
                .andExpect(status().isOk())
                .andExpect(content().string("User with email: praveen@gmail.com has been deleted."));
        verify(service).deleteUserByEmail("praveen@gmail.com");
    }

    @DisplayName("Test for login method")
    @Test
    void testLogin_Success() throws Exception {
        when(service.verifyUser(anyString(), anyString())).thenReturn("asimpleToken");
        mockMvc.perform(post("/moonbank/user/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(userInfoRequest)))
                .andExpect(status().isOk())
                .andExpect(content().string("asimpleToken"));
        verify(service).verifyUser(anyString(), anyString());
    }
}