package com.MoonBank.Moon.accountTest.entityTest;

import com.MoonBank.Moon.account.entity.MoonAc;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class MoonAcTest {

    @Test
    void prePersist() {
        MoonAc ac = new MoonAc();
        ac.prePersist();
        assertEquals(LocalDate.now(), ac.getAccountCreatedDate());
    }
}