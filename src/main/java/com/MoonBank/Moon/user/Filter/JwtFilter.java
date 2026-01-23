package com.MoonBank.Moon.user.Filter;

import com.MoonBank.Moon.security.service.JwtService;
import com.MoonBank.Moon.user.service.MyUserDetails;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Custom filter that intercepts every incoming HTTP request to validate
 * <p>
 * the JSON web token(jwt) provided in Authorization header
 * This filter ensures that authenticated users with valid tokens can access protected resources.
 * It extends {@link OncePerRequestFilter} to guarantee every single request must be authenticated
 */
@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtService jwtService;
    @Autowired
    private MyUserDetails myUserDetails;


    /**
     * check if any token present in the request header
     * It takes {@link HttpServletRequest}, {@link HttpServletResponse} and {@link FilterChain} for checking
     * every time client is authorised.
     * @param request  request that user send
     * @param response response that server sends to client
     * @param filterChain our response go to next filter in filter chain
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String path = request.getServletPath();
        if(path.equals("/moonbank/user/auth/login")
                || path.equals("/moonbank/user/register")
                || path.startsWith("/moonbank/user/register/admin/")
                || path.equals("/swagger-ui.html")
                || path.startsWith("/swagger-ui/")
                || path.equals("/swagger-ui/index.html")
                || path.equals("/v3/api-docs")
                || path.startsWith("/v3/api-docs/")){
            filterChain.doFilter(request, response);
            return;
        }
        String authHeader = request.getHeader("Authorization");
        String token = "";
        String email = "";
        /*
         * check the Header has value and that be starts with 'Bearer '
         * remove first 7 letters from the string ("Bearer ") that will be the token
         * extract username(email) from the token*/
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
            email = jwtService.extractUsername(token);
        }

        /*
          check if email is not null and email do not authenticate(if it is authenticated no need to check again)
          check if the email(username) present in the database with our MyUserDetails and store it.*/
        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = myUserDetails.loadUserByUsername(email);

            /*
             * check if the token is valid with jwtService
             * then take UsernamePasswordAuthenticationToken provide userDetails and authorities
             * */
            if (jwtService.validateToken(email, userDetails, token)) {
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        filterChain.doFilter(request, response);
    }
}
