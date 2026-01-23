package com.MoonBank.Moon.accountTest.mapperTest;

import com.MoonBank.Moon.account.dto.AccountRequest;
import com.MoonBank.Moon.account.entity.MoonAc;
import com.MoonBank.Moon.account.mapper.MapperDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class MapperDtoTest {

    @DisplayName("test for convertToAC method")
    @Test
    void TestConvertToAC(){
        AccountRequest request = AccountRequest.builder()
                .fullName("praveenK")
                .DOB(LocalDate.of(2004, 4, 13))
                .balance(1500)
                .address("house no :13, vidya apartment, Nellore, AndhraPradesh, India")
                .governmentID("9787985")
                .build();
        MoonAc ac = MapperDto.convertToAC(request);
        assertEquals(request.getFullName(), ac.getFullName());
        assertEquals(request.getDOB(), ac.getDOB());
        assertEquals(request.getBalance(), ac.getBalance());
        assertEquals(request.getAddress(), ac.getAddress());
        assertEquals(request.getGovernmentID(), ac.getGovernmentID());
    }

}