package com.MoonBank.Moon.account.mapper;

import com.MoonBank.Moon.account.dto.AccountRequest;
import com.MoonBank.Moon.account.entity.MoonAc;

/**
 * User don't need to send all fields present like account created at and id database will assign them these values
 * so user send data as request so we change that to {@link MoonAc} so it will be easy to access or store.*/
public class MapperDto {

    public static MoonAc convertToAC(AccountRequest request){
        return MoonAc.builder()
                .fullName(request.getFullName())
                .DOB(request.getDOB())
                .governmentID(request.getGovernmentID())
                .address(request.getAddress())
                .balance(request.getBalance())
                .build();
    }
}
