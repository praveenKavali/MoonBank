package com.MoonBank.Moon.transaction.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*
* UserInitiateB2B is used to transfer money from current account(login user account) to given account number*/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserInitiateB2B {
    private String accountNumber;
    private double amount;
}
