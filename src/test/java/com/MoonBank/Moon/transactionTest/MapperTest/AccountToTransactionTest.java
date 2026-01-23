package com.MoonBank.Moon.transactionTest.MapperTest;

import com.MoonBank.Moon.transaction.Mapper.AccountToTransaction;
import com.MoonBank.Moon.transaction.dto.AdminInitiateB2B;
import com.MoonBank.Moon.transaction.dto.AmountNeedToBeTransfer;
import com.MoonBank.Moon.transaction.dto.UserInitiateB2B;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AccountToTransactionTest {

    @Test
    void adminToTransaction() {
        AdminInitiateB2B admin = AdminInitiateB2B.builder()
                .acNumber1("MOON000000001")
                .acNumber2("MOON000000001")
                .amount(500).build();
        AmountNeedToBeTransfer amount = AccountToTransaction.adminToTransaction(admin);
        assertEquals(500, admin.getAmount());
    }

    @Test
    void userToTransaction() {
        UserInitiateB2B user = UserInitiateB2B.builder().amount(1500).build();
        AmountNeedToBeTransfer amount = AccountToTransaction.userToTransation(user);
        assertEquals(1500, amount.getAmount());
    }
}