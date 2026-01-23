package com.MoonBank.Moon.transaction.Mapper;

import com.MoonBank.Moon.transaction.dto.AmountNeedToBeTransfer;
import com.MoonBank.Moon.transaction.dto.AdminInitiateB2B;
import com.MoonBank.Moon.transaction.dto.UserInitiateB2B;

/**
 * AccountToTransaction is where we transfer the AdminInitiateB2B, UserInitiateB2B to AmountNeedToBeTransfer.*/
public class AccountToTransaction {
    /**
     * It transforms the adminRequest to transactionRequest
     * @param  requestForB2B contains two account numbers and amount that need to be withdrawn from one account to deposit
     * another account
     * @return AmountNeedToBeTransfer which contains the amount*/
    public static AmountNeedToBeTransfer adminToTransaction(AdminInitiateB2B requestForB2B){
        return AmountNeedToBeTransfer.builder()
                .amount(requestForB2B.getAmount()).build();
    }

    /**
     * It transforms the userRequest to AmountNeedToBeTransfer
     * @param request which contains the account number(to transfer the amount) and amount that need's to transfer
     * @return AmountNeedToBeTransfer which contains the amount*/
    public static AmountNeedToBeTransfer userToTransation(UserInitiateB2B request){
        return AmountNeedToBeTransfer.builder()
                .amount(request.getAmount()).build();
    }
}
