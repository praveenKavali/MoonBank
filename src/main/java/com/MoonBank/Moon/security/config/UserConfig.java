package com.MoonBank.Moon.security.config;

import com.MoonBank.Moon.user.Filter.JwtFilter;
import com.MoonBank.Moon.user.service.MyUserDetails;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configuration class for creating various bean
 * <p>
 * Provides beans for security
 * Responsibilities:
 * <ul>
 *     <li>Security filter for authentication</li>
 *     <li>Authentication provider for authentication</li>
 *     <li>Password encoder for encoding passwords</li>
 *     <li>Authentication manager for managing authentication process</li>
 * </ul>
 */
@EnableWebSecurity
@Configuration
@EnableMethodSecurity
public class UserConfig {
    @Autowired
    private MyUserDetails myUserDetails;
    @Autowired
    private JwtFilter jwtFilter;

    /**
     * Responsibilities:
     * <ol>
     *     <li>Disables csrf </li>
     *     <li>Permits all requests to /User/Register and /User/Login endpoints without authentication</li>
     *     <li>Requires authentication for any other request</li>
     *     <li>Sets session management policy to stateless (no sessions will be created)</li>
     *     <li>Provides basic OAuth</li>
     * </ol>
     *
     * @param http for changing the various values
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {
        return http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth ->
                        auth.requestMatchers("/moonbank/user/register",
                                        "/moonbank/user/register/admin/**",
                                        "/moonbank/user/auth/login").permitAll()
                                .requestMatchers(
                                        "/swagger-ui/**",
                                        "/swagger-ui.html",
                                        "/v3/api-docs/**",
                                        "/v3/api-docs").permitAll()
                                .anyRequest().authenticated())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .addSecurityItem(new SecurityRequirement().addList("BearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("BearerAuth", new SecurityScheme().name("BearerAuth")
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));

    }

    /**
     * Provides {@link AuthenticationProvider} bean.
     * <p>
     * provides basic authentication and assigns {@link org.springframework.security.core.userdetails.UserDetails}
     * and {@link BCryptPasswordEncoder} for {@link DaoAuthenticationProvider}
     *
     * @return authentication provider which is used as default authentication provider
     * @throws AuthenticationException if the AuthenticationProvider cannot be created
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider(myUserDetails);
        authenticationProvider.setPasswordEncoder(passwordEncoder());
        return authenticationProvider;
    }

    /**
     * Provides {@link BCryptPasswordEncoder} bean.
     * <p>
     * this method allow spring to inject the BCryptPasswordEncoder to other components suc as
     * (e.g, service) for encoding password to store in database.
     *
     * @return BCryptPasswordEncoder instance used for encoding password
     */
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Provides {@link AuthenticationManager} bean from given {@link AuthenticationConfiguration}
     * <p>
     * this method allow spring to inject the AuthenticationManager to other components
     * such as (e.g, service) for performing authentication during login process
     *
     * @param configuration spring security authentication configuration
     * @return Authentication manager instance
     * @throws AuthenticationException if the AuthenticationManager cannot be created
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) {
        return configuration.getAuthenticationManager();
    }
}
