package com.MoonBank.Moon.transaction.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*
* AdminInitiateB2B is used to withdraw given amount of money from first account, then deposit that money to second
* account*/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AdminInitiateB2B {
    private String acNumber1;
    private double amount;
    private String acNumber2;
}
