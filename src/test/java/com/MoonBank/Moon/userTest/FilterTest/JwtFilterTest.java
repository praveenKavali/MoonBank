package com.MoonBank.Moon.userTest.FilterTest;

import com.MoonBank.Moon.security.service.JwtService;
import com.MoonBank.Moon.user.Filter.JwtFilter;
import com.MoonBank.Moon.user.entity.Roles;
import com.MoonBank.Moon.user.entity.UserInfo;
import com.MoonBank.Moon.user.service.MyUserDetails;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class JwtFilterTest {
    @Mock
    private JwtService jwtService;
    @Mock
    private MyUserDetails userDetails;
    @Mock
    private HttpServletRequest request;
    @Mock
    private HttpServletResponse response;
    @Mock
    private FilterChain chain;
    @InjectMocks
    private JwtFilter filter;

    @BeforeEach
    void setUp(){
        SecurityContextHolder.clearContext();
    }

    @Nested
    @DisplayName("Tests for findAllUsers method")
    class testDoFilterInternal {
        /**
         * first failure case will check for any authorization is present, if there is no present it will be roll back*/
        @DisplayName("Failure 1 no authorization is present")
        @Test
        void testDoFilterInternal_NoAuth() throws Exception {
            when(request.getHeader(anyString())).thenReturn(null);
            when(request.getServletPath()).thenReturn("/moonbank");
            filter.doFilter(request, response, chain);
            assertNull(SecurityContextHolder.getContext().getAuthentication());
            verify(chain).doFilter(request, response);
            verify(request).getHeader(anyString());
        }

        /**
         * second failure case will be there is an authorization, but it was not started with 'Bearer '
         * so it will roll back*/
        @DisplayName("Failure 2 invalid Header")
        @Test
        void testDoFilterInternal_Invalid_Auth() throws Exception{
            when(request.getHeader("Authorization")).thenReturn("InvalidToken");
            when(request.getServletPath()).thenReturn("/moonbank");
            filter.doFilter(request, response, chain);
            assertNull(SecurityContextHolder.getContext().getAuthentication());
            verify(chain).doFilter(request, response);
            verify(request).getHeader(anyString());
        }

        /**
         * Third failure case will be, It presents authorization and starts with 'Bearer '
         * but we can not extract username(email) from it. It fails to verify signature with secret key or parse claims*/
        @DisplayName("Failure 3 token is invalid")
        @Test
        void testDoFilterInternal_Email_Null() throws Exception{
            String token = "valid.jwt.token";
            when(request.getHeader("Authorization")).thenReturn("Bearer valid.jwt.token");
            when(request.getServletPath()).thenReturn("/moonbank");
            filter.doFilter(request, response, chain);
            assertNull(jwtService.extractUsername(token));
            verify(chain).doFilter(request, response);
            verify(request).getHeader("Authorization");
            verify(jwtService, times(2)).extractUsername(anyString());
        }

        /**
         * Fourth failure case will be, it extracts username(email) but spring Security has not set any
         * authentication for it*/
        @DisplayName("Failure 4 SecurityContextHolder is null")
        @Test
        void testDoFilterInternal_SecurityContent_null() throws Exception{
            String token = "valid.jwt.token";
            String email = "praveen@gmail.com";
            SecurityContextHolder.getContext().setAuthentication(null);
            SecurityContext mocker = mock(SecurityContext.class);
            when(mocker.getAuthentication()).thenReturn(null);
            when(request.getServletPath()).thenReturn("/moonbank");
            SecurityContextHolder.setContext(mocker);
            when(request.getHeader("Authorization")).thenReturn("Bearer valid.jwt.token");
            when(jwtService.extractUsername(token)).thenReturn(email);

            filter.doFilter(request, response, chain);
            assertNull(SecurityContextHolder.getContext().getAuthentication());
            verify(chain).doFilter(request, response);
            verify(request).getHeader("Authorization");
            verify(jwtService).extractUsername(anyString());
        }

        /**
         * Fifth failure case will be, we extracted the email but is invalid email*/
        @DisplayName("Failure 5 email is Invalid")
        @Test
        void testDoFilterInternal_Email_Invalid() throws Exception{
            String token = "valid.jwt.token";
            String email = "praveen@gmail.com";
            when(request.getHeader("Authorization")).thenReturn("Bearer valid.jwt.token");
            when(jwtService.extractUsername(token)).thenReturn(email);
            when(request.getServletPath()).thenReturn("/moonbank");
            filter.doFilter(request, response, chain);
            assertNull(SecurityContextHolder.getContext().getAuthentication());
            verify(chain).doFilter(request, response);
            verify(request).getHeader("Authorization");
            verify(jwtService).extractUsername(anyString());
        }

        /**
         * Sixth failure case will be, token is invalid means token expired or email and user details in
         * database may not be matched*/
        @DisplayName("Failure 6 token is expired")
        @Test
        void testDoFilterInternal_token_Expired() throws Exception{
            String token = "valid.jwt.token";
            String email = "praveen@gmail.com";
            UserDetails user = UserInfo.builder().id(1).email("praveen@gmail.com").build();
            Authentication auth = mock(Authentication.class);
            SecurityContext mocked = mock(SecurityContext.class);

            when(request.getServletPath()).thenReturn("/moonbank");
            when(request.getHeader("Authorization")).thenReturn("Bearer valid.jwt.token");
            when(jwtService.extractUsername(token)).thenReturn(email);
           // when(userDetails.loadUserByUsername(email)).thenReturn(user);
            when(mocked.getAuthentication()).thenReturn(auth);
            //when(jwtService.validateToken(email, user, token)).thenReturn(false);

            SecurityContextHolder.setContext(mocked);
            filter.doFilter(request, response, chain);

            verify(chain).doFilter(request, response);
            verify(request).getHeader("Authorization");
            verify(jwtService).extractUsername(token);
            //verify(userDetails).loadUserByUsername(email);
        }

        @DisplayName("Success")
        @Test
        void testDoFilterInternalSuccess() throws Exception{
            String token = "valid.jwt.token";
            String email = "praveen@gmail.com";
            UserDetails user = UserInfo.builder().id(1).email("praveen@gmail.com").role(Roles.USER).build();
            Authentication auth = mock(Authentication.class);
            SecurityContext mocked = mock(SecurityContext.class);
            UsernamePasswordAuthenticationToken name = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
            name.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            when(request.getHeader("Authorization")).thenReturn("Bearer valid.jwt.token");
            when(jwtService.extractUsername(token)).thenReturn(email);
            //when(userDetails.loadUserByUsername(email)).thenReturn(user);
            when(mocked.getAuthentication()).thenReturn(auth);
            //when(jwtService.validateToken(email, user, token)).thenReturn(true);
            when(request.getServletPath()).thenReturn("/moonbank");

            SecurityContextHolder.setContext(mocked);
            SecurityContextHolder.getContext().setAuthentication(name);
            filter.doFilter(request, response, chain);

            verify(chain).doFilter(request, response);
            verify(request).getHeader("Authorization");
            verify(jwtService).extractUsername(token);
            //verify(userDetails).loadUserByUsername(email);
        }
    }
}
