package com.MoonBank.Moon.user.service;

import com.MoonBank.Moon.security.service.JwtService;
import com.MoonBank.Moon.user.dto.UserInfoResponse;
import com.MoonBank.Moon.user.entity.Roles;
import com.MoonBank.Moon.user.entity.UserInfo;
import com.MoonBank.Moon.user.mapper.Mapper;
import com.MoonBank.Moon.user.repository.UserRepo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Service class that handles business logic related to user management.
 * <p>
 * Provides methods to create, update, delete, and retrieve users from the database.
 * It also integrates with Spring Security for authentication and JWT token generation.
 * <p>
 * Responsibilities:
 * <ul>
 *   <li>Encoding user passwords before saving</li>
 *   <li>Assigning roles (USER/ADMIN) based on registration logic</li>
 *   <li>Validating login credentials and generating JWT tokens</li>
 *   <li>Throwing appropriate exceptions when users are not found or conflicts occur</li>
 * </ul>
 *
 * @author Praveen Kavali
 * @version 1.0
 * @since 2026-01-17
 */

@Service
public class UserService {
    private final UserRepo repo;
    private final BCryptPasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    @Value("${admin.secret}")
    private String adminSecret;

    public UserService(UserRepo repo, BCryptPasswordEncoder encoder, AuthenticationManager authenticationManager, JwtService jwtService, @Value("${admin.secret}")String value) {
        this.repo = repo;
        this.encoder = encoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.adminSecret = value;
    }

    /**
     * find the all users from the database as a list
     *
     * @return data in response dto format
     * converts the user entity to response dto format
     */
    public List<UserInfoResponse> findAllUsers() {
        return repo.findAll().stream()
                .map(Mapper::convertToResponse)
                .toList();
    }

    /**
     * Finds the user details using email
     *
     * @param email to find the user from database
     * @return UserInfoResponse
     * @throws UsernameNotFoundException converts the user entity to response dto format
     *
     */
    public UserInfoResponse findUserByEmail(String email) {
        UserInfo user = repo.findByEmail(email).orElseThrow(
                () -> new UsernameNotFoundException("No user found with email: " + email));
        return Mapper.convertToResponse(user);
    }

    /**
     * Creates a user to the database
     *
     * <p>
     * BCryptPasswordEncoder is used to encode the password before saving to database
     *
     * @param userInfo to save it to the database
     * @return UserInfoResponse contains the saved user details in response dto format
     * @throws ResponseStatusException if user is already exist with that email
     */
    public UserInfoResponse saveUser(UserInfo userInfo) {
        if (repo.findByEmail(userInfo.getEmail()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User already exists with email: " + userInfo.getEmail());
        }
        String encodedPassword = encoder.encode(userInfo.getPassword());
        userInfo.setPassword(encodedPassword);
        UserInfo savedUser = repo.save(userInfo);
        return Mapper.convertToResponse(savedUser);
    }

    /**
     * creating user to database has role ADMIN
     *
     * @param secret   a secret password to check if he is admin or not
     * @param userInfo to save it to the database
     * @return UserInfoResponse contains the saved user details in response dto format
     * @throws ResponseStatusException if user is already exist with that email
     */
    public UserInfoResponse saveAdminUser(String secret, UserInfo userInfo) {
        if (repo.findByEmail(userInfo.getEmail()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "User already exists with email: " + userInfo.getEmail());
        }

        UserInfo user = new UserInfo();
        user.setId(userInfo.getId());
        user.setPassword(encoder.encode(userInfo.getPassword()));
        user.setEmail(userInfo.getEmail());
        if (adminSecret.equals(secret)) {
            user.setRole(Roles.ADMIN);
        } else {
            user.setRole(Roles.USER); // fallback
        }
        return Mapper.convertToResponse(repo.save(user));
    }

    /**
     * updates a user's password
     *
     * @param email       the user's email
     * @param newPassword the new password to be set
     * @return updated user info in response dto format
     * @throws UsernameNotFoundException if no user found with that email
     *
     */
    public UserInfoResponse updatePassword(String email, String newPassword) {
        UserInfo userInfo = repo.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("No user found with email: " + email));
        userInfo.setPassword(encoder.encode(newPassword));
        return Mapper.convertToResponse(repo.save(userInfo));
    }

    /**
     * delete a user details
     *
     * @param email the user's email to be deleted
     * @return message if we delete successfully
     * @throws UsernameNotFoundException if no user found with that email
     */
    public String deleteUserByEmail(String email) {
        UserInfo userInfo = repo.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException("No user found with email: " + email));
        repo.delete(userInfo);
        return "User with email: " + email + " has been deleted.";
    }

    /**
     * verify userInfo (Login)
     * <p>
     * we can check if the details user send are valid (login info)
     * Check if the given userInfo is authenticated using {@link Authentication}
     * We have created a {@link AuthenticationManager} bean we autowired it and use that to authenticated
     * by giving {@link UsernamePasswordAuthenticationToken} which take username and password from user.
     * If userInfo is authenticated we generate a JWT token which will be validated for 10 minutes.
     * @param email for searching in database
     * @param password for login to that user
     * @return a jwt token which will be active for 10 minutes
     * @throws ResponseStatusException if we don't have user details in database
     */
    public String verifyUser(String email, String password) {
        Authentication auth = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                email, password));
        if (!auth.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Such user is not present");
        }
        return jwtService.generateToken(email);
    }
}
