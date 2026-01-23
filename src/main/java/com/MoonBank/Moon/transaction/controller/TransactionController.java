package com.MoonBank.Moon.transaction.controller;

import com.MoonBank.Moon.account.entity.MoonAc;
import com.MoonBank.Moon.transaction.dto.AdminInitiateB2B;
import com.MoonBank.Moon.transaction.dto.AmountNeedToBeTransfer;
import com.MoonBank.Moon.transaction.dto.UserInitiateB2B;
import com.MoonBank.Moon.transaction.entity.TransactionHistory;
import com.MoonBank.Moon.transaction.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/moonbank/transaction")
public class TransactionController {

    @Autowired
    private TransactionService service;

    /**
     * ADMIN can view all transactions that happened on the server.
     * It uses Get mapping to get response from the server
     * @return has a list of transactions that stored on database.*/
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<List<TransactionHistory>> getAllTransactions(){
        return ResponseEntity.ok(service.allTransactions());
    }

    /**
     * Retrieves the details about particular transaction based on the id.
     * @param id for finding that particular transaction from database
     * @return Transaction data
     * @throws UsernameNotFoundException if transaction is not present with that id */
    @GetMapping("/{id}")
    public ResponseEntity<TransactionHistory> getTransactionById(@PathVariable int id){
        return ResponseEntity.status(HttpStatus.FOUND).body(service.findTransactionById(id));
    }

    /**
     * Withdraw money from account is one of the core features of any bank. so moon bank also one of it.
     * @param request it contains money that need to be withdrawn
     * @return account details after withdrawn money
     * @throws ResponseStatusException if you are not log in to the server or there is no account present to that user
     * @throws RuntimeException if enter amount is less than zero ot amount is greater than balance*/
    @PostMapping("/withdraw")
    public ResponseEntity<MoonAc> withdrawMoney(@AuthenticationPrincipal UserDetails userDetails,
                                                @RequestBody AmountNeedToBeTransfer request){
        return ResponseEntity.ok(service.withdrawMoney(userDetails, request));
    }

    /**
     * Deposit money to account is one of the core features of bank. so moon bank also implement it.
     * @param request it contains money that need to be credited.
     * @return account details after deposit money
     * @throws ResponseStatusException if you are not log in to the server or there is no account present to that user
     * @throws RuntimeException if enter amount is less than zero.*/
    @PostMapping("/deposit")
    public ResponseEntity<MoonAc> depositMoney(@AuthenticationPrincipal UserDetails userDetails,
                                                           @RequestBody AmountNeedToBeTransfer request){
        return ResponseEntity.ok(service.depositMoney(userDetails, request));
    }

    /**
     * Bank To Bank transfer one of the core features of any bank, so moon bank also have that feature
     * @param request contains how much money you want to transfer and the account number to transfer
     * @return a String response
     * @throws ResponseStatusException if you are not login with the current
     * @throws UsernameNotFoundException if no account present with given accountNumber*/
    @PostMapping("/B2B")
    public ResponseEntity<String> b2B(@AuthenticationPrincipal UserDetails userDetails,
                                      @RequestBody UserInitiateB2B request){
        return ResponseEntity.ok(service.bankToBank(userDetails, request));
    }

    /**
     * Bank To Bank transaction initiated by admin
     * @param request which contains bank account numbers of the two account(one is the amount that will be debited and
     * other will be the account the credit money).
     * @return a message if transaction is successful.
     * @throws UsernameNotFoundException if no account found which the given account number.*/
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/B2B/admin")
    public ResponseEntity<String> b2BInitiatedByAdmin(@RequestBody AdminInitiateB2B request){
        return ResponseEntity.ok(service.bankToBankAdmin(request));
    }
}
