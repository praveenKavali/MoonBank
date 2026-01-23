package com.MoonBank.Moon.account.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * AccountRequest has the data that user enters when creating an account. They must enter this fields even though they
 * don't need to provide accurate values(real values)*/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountRequest {
    private String fullName;
    private double balance;
    private LocalDate DOB;
    private String governmentID;
    private String address;
}
