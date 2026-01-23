package com.MoonBank.Moon.transaction.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*
* AmountNeedToBeTransfer is used to deposit or withdraw money from account. It is used in service and controller class to send
* deposit or withdraw money.*/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AmountNeedToBeTransfer {
    private double amount;
}
