package com.MoonBank.Moon.user.controller;

import com.MoonBank.Moon.user.dto.UserInfoRequest;
import com.MoonBank.Moon.user.dto.UserInfoResponse;
import com.MoonBank.Moon.user.entity.UserInfo;
import com.MoonBank.Moon.user.mapper.Mapper;
import com.MoonBank.Moon.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Rest controller class for managing User resource. It provides end points for creating, updating,
 * retrieving, deleting and verifying users.
 */
@RequestMapping("/moonbank/user")
@RestController
public class UserController {

    private UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    /**
     * Retrieves all users as list in form
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<List<UserInfoResponse>> getAllUsers() {
        return ResponseEntity.ok(service.findAllUsers());
    }

    /**
     * Retrieves a particular user by filtering database
     *
     * @param email for searching in the database
     * @return return the user based on the email in dto format
     * @throws UsernameNotFoundException if no user is present in the database with given email
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{email}")
    public ResponseEntity<UserInfoResponse> getUserByEmail(@Valid @PathVariable String email) {
        return ResponseEntity.status(HttpStatus.FOUND).body(service.findUserByEmail(email));
    }

    /**
     * Register the user by taking username(email), password and roles.
     *
     * @param userData which will be sent by the user
     * @return user sample which contain username(email), id and roles
     * @throws ResponseStatusException if a user already present with the given email
     */
    @PostMapping("/register")
    public ResponseEntity<UserInfoResponse> registerUser(@Valid @RequestBody UserInfoRequest userData){
        UserInfo user = Mapper.convertToEntity(userData);
        return ResponseEntity.status(HttpStatus.CREATED).body(service.saveUser(user));
    }

    /**
     * Register the Admin by taking username(email), password and roles.
     *
     * <p>
     * In order register as admin you need to send a special password in url
     * @param userData which will be sent by the user
     * @return user sample which contain username(email), id and roles
     * @throws ResponseStatusException if a user already present with the given email
     */
    @PostMapping("register/admin/{key}")
    public ResponseEntity<UserInfoResponse> registerAdmin(@Valid @RequestBody UserInfoRequest userData,
                                                          @PathVariable("key") String key){
        UserInfo user = Mapper.convertToEntity(userData);
        return ResponseEntity.status(HttpStatus.CREATED).body(service.saveAdminUser(key, user));
    }

    /**
     * Updates a user password.
     *
     * @param request which contain email and new password
     * @return a user dto
     * @throws UsernameNotFoundException if user is not present with the given email*/
    @PutMapping("/update")
    public ResponseEntity<UserInfoResponse> updatePassword(@Valid @RequestBody UserInfoRequest request){
        return ResponseEntity.status(HttpStatus.OK).body(service.updatePassword(request.getEmail(), request.getPassword()));
    }

    /**
     * Delete a user by providing email.
     *
     * @param email to delete a user
     * @return a delete successful message
     * @throws UsernameNotFoundException if no user found with that email*/
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete/{email}")
    public ResponseEntity<String> deleteUser(@PathVariable String email){
        return ResponseEntity.status(HttpStatus.OK).body(service.deleteUserByEmail(email));
    }

    /**
     * Login into server providing username and password
     *
     * @param request which contain email and password
     * @return a token which will be valid for 10 minutes so you can perform operation during this time.
     * @throws ResponseStatusException if your details are not match with any users from database*/
    @PostMapping("/auth/login")
    public ResponseEntity<String> login(@RequestBody UserInfoRequest request){
        return ResponseEntity.ok(service.verifyUser(request.getEmail(), request.getPassword()));
    }
}
