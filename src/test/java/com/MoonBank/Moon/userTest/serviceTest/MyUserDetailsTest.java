package com.MoonBank.Moon.userTest.serviceTest;

import com.MoonBank.Moon.user.entity.Roles;
import com.MoonBank.Moon.user.entity.UserInfo;
import com.MoonBank.Moon.user.repository.UserRepo;
import com.MoonBank.Moon.user.service.MyUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MyUserDetailsTest {

    @Mock
    private UserRepo repo;
    @InjectMocks
    private MyUserDetails myUserDetails;
    private UserInfo userInfo;

    @BeforeEach
    void setUp(){
        userInfo = UserInfo.builder()
                .id(1)
                .email("praveen@gmail.com")
                .role(Roles.USER)
                .password("pra123")
                .build();
    }

    @Nested
    @DisplayName("Tests for loadUserByUsername method")
    class testLoadUserByUsername {
        @DisplayName("Success")
        @Test
        void testLoadUserByName_Success(){
            when(repo.findByEmail(anyString())).thenReturn(Optional.of(userInfo));
            UserDetails user = myUserDetails.loadUserByUsername("praveen@gmail.com");
            assertEquals("pra123", user.getPassword());
            assertEquals(user.getUsername(), user.getUsername());
            verify(repo).findByEmail(anyString());
        }

        @DisplayName("Failure")
        @Test
        void testLoadUserByName_Failure(){
            when(repo.findByEmail(anyString())).thenReturn(Optional.empty());
            UsernameNotFoundException ex = assertThrows(UsernameNotFoundException.class, ()->
                    myUserDetails.loadUserByUsername("praveen@gmail.com"));
            assertEquals("User not found with email: praveen@gmail.com", ex.getMessage());
            verify(repo).findByEmail(anyString());
        }
    }
}
