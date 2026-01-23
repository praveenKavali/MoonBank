package com.MoonBank.Moon.userTest.serviceTest;

import com.MoonBank.Moon.security.service.JwtService;
import com.MoonBank.Moon.user.dto.UserInfoResponse;
import com.MoonBank.Moon.user.entity.Roles;
import com.MoonBank.Moon.user.entity.UserInfo;
import com.MoonBank.Moon.user.repository.UserRepo;
import com.MoonBank.Moon.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepo repo;
    @Mock
    private BCryptPasswordEncoder encoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtService jwtService;
    @InjectMocks
    private UserService service;
    private UserInfo userInfo;

    @BeforeEach
    void setUp() {
        userInfo = UserInfo.builder()
                .id(1)
                .email("praveen@gmail.com")
                .password(encoder.encode("pra12345"))
                .build();
    }

    @Nested
    @DisplayName("Tests for findAllUsers method")
    class findAllUsersTests {
        @DisplayName("Successful retrieval of all users")
        @Test
        void testFindAllUsersSuccess() {
            when(repo.findAll()).thenReturn(List.of(userInfo));
            List<UserInfoResponse> users = service.findAllUsers();
            assertEquals(1, users.size());
            verify(repo).findAll();
        }
    }

    @Nested
    @DisplayName("Tests for findUserByEmail method")
    class findUserByEmailTests {
        @DisplayName("Success")
        @Test
        void testFindUserByEmailSuccess() {
            when(repo.findByEmail(anyString())).thenReturn(Optional.of(userInfo));
            UserInfoResponse foundUser = service.findUserByEmail("praveen@gmail.com");
            assertEquals("praveen@gmail.com", foundUser.getEmail());
            verify(repo).findByEmail(anyString());
        }

        @DisplayName("Failure")
        @Test
        void testFindUserByEmailFailure() {
            when(repo.findByEmail("praveen@gmail.com")).thenReturn(Optional.empty());
            UsernameNotFoundException ex = assertThrows(UsernameNotFoundException.class, () ->
                    service.findUserByEmail("praveen@gmail.com"));
            assertEquals("No user found with email: praveen@gmail.com", ex.getMessage());
        }
    }

    @Nested
    @DisplayName("Tests for saveUser method")
    class saveUserTests {
        @DisplayName("Success")
        @Test
        void testSaveUserSuccess(){
            when(repo.save(any())).thenReturn(userInfo);
            when(repo.findByEmail(anyString())).thenReturn(Optional.empty());
            String pass = encoder.encode("pra12345");
            UserInfoResponse user = service.saveUser(userInfo);
            assertEquals(pass, repo.save(userInfo).getPassword());
            assertEquals(1, user.getId());
            verify(repo).findByEmail(anyString());
            verify(encoder, times(2)).encode(anyString());
            verify(repo, times(2)).save(any());
        }

        @DisplayName("Failure")
        @Test
        void testSaveUserFailure(){
            when(repo.findByEmail(anyString())).thenReturn(Optional.of(userInfo));
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                    service.saveUser(userInfo));
            assertEquals("User already exists with email: praveen@gmail.com", ex.getReason());
            assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
            verify(repo).findByEmail(anyString());
            verify(repo, times(0)).save(any());
        }
    }

    @Nested
    @DisplayName("Tests for saveAdminUser method")
    class saveAdminUserTests {
        @DisplayName("Success")
        @Test
        void testSaveAdminUser(){
            String secret= "MoonBankAdmin123";
            service = new UserService(repo, encoder,authenticationManager, jwtService, secret);
            when(repo.findByEmail(anyString())).thenReturn(Optional.empty());
            when(repo.save(any(UserInfo.class))).thenAnswer(invocation -> invocation.getArgument(0));
            UserInfoResponse user = service.saveAdminUser(secret, userInfo);
            assertEquals(Roles.ADMIN, user.getRole());
            InOrder inOrder = inOrder(repo);
            verify(repo).findByEmail(anyString());
            verify(encoder).encode(anyString());
            verify(repo).save(any());
        }

        @DisplayName("Failure User exist")
        @Test
        void testSaveAdminUserTestFailureUserAllReadyExist(){
            when(repo.findByEmail(anyString())).thenReturn(Optional.of(userInfo));
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                    service.saveAdminUser("MoonBankAdmin123", userInfo));
            assertEquals("User already exists with email: " + userInfo.getEmail(), ex.getReason());
            assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
            verify(repo).findByEmail(anyString());
            verify(repo, times(0)).save(any());
            verify(encoder, times(1)).encode(anyString());
        }

        @DisplayName("Failure secret code not matched")
        @Test
        void testSaveAdminUserTestFailureCodeNotMatched(){
            service = new UserService(repo, encoder,authenticationManager, jwtService, "MoonBankAdmin123");
            when(repo.findByEmail(anyString())).thenReturn(Optional.empty());
            when(repo.save(any(UserInfo.class))).thenAnswer(invocation ->  invocation.getArgument(0));
            UserInfoResponse user = service.saveAdminUser("MoonBankAdmin1234", userInfo);
            assertEquals(Roles.USER, user.getRole());
            InOrder inOrder = inOrder(repo);
            verify(repo).findByEmail(anyString());
            verify(repo).save(any());
            verify(encoder).encode(anyString());
        }
    }

    @Nested
    @DisplayName("Test for updatePassword method")
    class updatePasswordTest {
        @DisplayName("Success")
        @Test
        void testUpdatePasswordSuccess(){
            userInfo.setPassword(encoder.encode("pra123"));
            when(repo.findByEmail(anyString())).thenReturn(Optional.of(userInfo));
            when(repo.save(any())).thenReturn(userInfo);
            String newPass = encoder.encode("pra123");
            UserInfo user = repo.save(userInfo);
            UserInfoResponse user1 = service.updatePassword("praveen@gmail.com", "pra123");
            assertEquals(newPass, user.getPassword());
            assertEquals(1, user1.getId());
            verify(repo).findByEmail(anyString());
            verify(repo, times(2)).save(any());
            verify(encoder, times(4)).encode(anyString());
        }

        @DisplayName("Failure")
        @Test
        void testUpdatePasswordFailure(){
            when(repo.findByEmail(anyString())).thenReturn(Optional.empty());
            UsernameNotFoundException ex = assertThrows(UsernameNotFoundException.class, () ->
                    service.updatePassword("praveen@gmail.com", "pra123"));
            assertEquals("No user found with email: praveen@gmail.com", ex.getMessage());
            verify(repo).findByEmail(anyString());
            verify(repo, times(0)).save(any());
            verify(encoder).encode(anyString());
        }
    }

    @Nested
    @DisplayName("Tests for deleteUserByEmail method")
    class deleteUserByEmailTest {
        @DisplayName("Success")
        @Test
        void testDeleteUserByEmailSuccess(){
            when(repo.findByEmail(anyString())).thenReturn(Optional.of(userInfo));
            doNothing().when(repo).delete(any());
            String result = service.deleteUserByEmail("praveen@gmail.com");
            assertEquals("User with email: praveen@gmail.com has been deleted.", result);
            verify(repo).findByEmail(anyString());
            verify(repo).delete(userInfo);
        }

        @DisplayName("Failure")
        @Test
        void testDeleteUserByEmailFailure(){
            when(repo.findByEmail(anyString())).thenReturn(Optional.empty());
            UsernameNotFoundException ex = assertThrows(UsernameNotFoundException.class, () ->
                    service.deleteUserByEmail("praveen@gmail.com"));
            assertEquals("No user found with email: praveen@gmail.com", ex.getMessage());
            verify(repo).findByEmail(anyString());
            verify(repo, times(0)).deleteById(anyInt());
        }
    }

    @Nested
    @DisplayName("Tests for verifyUser method")
    class verifyUserTest {
        @DisplayName("Success")
        @Test
        void testVerifyUserSuccess(){
            Authentication mock = mock(Authentication.class);
            when(mock.isAuthenticated()).thenReturn(true);
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(mock);
            when(jwtService.generateToken("praveen@gmail.com")).thenReturn("A-Fake-Key");
            String token = service.verifyUser(userInfo.getEmail(), userInfo.getPassword());
            assertEquals("A-Fake-Key", token);
            verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
            verify(mock).isAuthenticated();
            verify(jwtService).generateToken("praveen@gmail.com");
        }

        @DisplayName("Failure")
        @Test
        void testVerifyUserFailure(){
            Authentication mock = mock(Authentication.class);
            when(mock.isAuthenticated()).thenReturn(false);
            when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(mock);
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                    service.verifyUser(userInfo.getEmail(), userInfo.getPassword()));
            assertEquals("Such user is not present", ex.getReason());
            assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
            verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
            verify(mock).isAuthenticated();
            verify(jwtService, times(0)).generateToken(anyString());
        }
    }
}
