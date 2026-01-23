package com.MoonBank.Moon.account.controller;

import com.MoonBank.Moon.account.dto.AccountRequest;
import com.MoonBank.Moon.account.entity.MoonAc;
import com.MoonBank.Moon.account.service.MoonBankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * A controller class to produce crud api's */
@RestController
@RequestMapping("/moonbank")
public class MoonBankController {
    @Autowired
    private MoonBankService service;

    /**
     * Retries a list of accounts from database, use {@link GetMapping} to retries the data
     * Only ADMIN can use this method*/
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/accounts")
    public ResponseEntity<List<MoonAc>> getAllAccounts() {
        return ResponseEntity.ok(service.getAllAccounts());
    }

    /**
     * <p>
     * Get an account by searching through database based on the id. use {@link GetMapping} to get the data
     * only ADMIN can use this method
     * @param id for searching in database
     * @return account details
     * @throws org.springframework.security.core.userdetails.UsernameNotFoundException if no account found with id*/
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/account/id/{id}")
    public ResponseEntity<MoonAc> getAccountById(@PathVariable int id) {
        return ResponseEntity.status(HttpStatus.FOUND).body(service.findAccountById(id));
    }

    /**
     * <p>
     * Get an account by searching through database based on the account number. use {@link GetMapping} to get the data
     * only ADMIN can use this method
     * @param acNum for searching in database
     * @return account details
     * @throws org.springframework.security.core.userdetails.UsernameNotFoundException if no account found with id*/
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/account/num/{acNum}")
    public ResponseEntity<MoonAc> getAccountByNum(@PathVariable String acNum) {
        return ResponseEntity.status(HttpStatus.FOUND).body(service.findAccountByAcNumber(acNum));
    }
    /**
     * Create an account by taking account details from user.
     * @param userDetails after authenticating our details will be stored and Spring security know about it so here I use
     * {@link AuthenticationPrincipal} to get {@link UserDetails} which contain username(email) and password.
     * @param accountRequest contains the details for creating account.
     * @return account information of the stored account details
     * @throws ResponseStatusException if an account is present with the given details. */
    @PostMapping("/createAccount")
    public ResponseEntity<MoonAc> createAccount(@AuthenticationPrincipal UserDetails userDetails,
                                                @RequestBody AccountRequest accountRequest){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createAccount(userDetails, accountRequest));
    }

    /**
     * Update an account by taking account details from user.
     * @param accountRequest which contains new details that need to be updated
     * @param userDetails after authenticating our details will be stored and Spring security know about it so here I use
     * @return account information of the stored account details
     * @throws org.springframework.security.core.userdetails.UsernameNotFoundException if an account is not present with the given details.*/
    @PutMapping("/updateAccount")
    public ResponseEntity<MoonAc> updateAccount(@AuthenticationPrincipal UserDetails userDetails,
                                                @RequestBody AccountRequest accountRequest){
        return ResponseEntity.ok(service.updateAccountDetails(userDetails, accountRequest));
    }

    /**
     * Retrieve about account details
     * @param userDetails contains name and password
     * @return a String about account*/
    @GetMapping("/accountDetails")
    public ResponseEntity<String> getAccountDetails(@AuthenticationPrincipal UserDetails userDetails){
        return ResponseEntity.ok(service.getBankAccountDetails(userDetails));
    }
}
