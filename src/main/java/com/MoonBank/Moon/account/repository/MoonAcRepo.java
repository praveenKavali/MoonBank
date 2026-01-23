package com.MoonBank.Moon.account.repository;

import com.MoonBank.Moon.account.entity.MoonAc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MoonAcRepo extends JpaRepository<MoonAc, Integer> {

    //Find account by government id
    MoonAc findByGovernmentID(String governmentID);
    //Find account by accountNumber
    Optional<MoonAc> findByAccountNumber(String accountNumber);

}
