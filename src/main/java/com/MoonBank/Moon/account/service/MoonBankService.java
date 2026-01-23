package com.MoonBank.Moon.account.service;

import com.MoonBank.Moon.account.dto.AccountRequest;
import com.MoonBank.Moon.account.entity.MoonAc;
import com.MoonBank.Moon.account.mapper.MapperDto;
import com.MoonBank.Moon.account.repository.MoonAcRepo;
import com.MoonBank.Moon.user.entity.UserInfo;
import com.MoonBank.Moon.user.repository.UserRepo;
import jakarta.transaction.Transactional;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Service class that handles business logic related to Moon management.
 * Provides methods to create, update, delete, and retrieve users from the database.*/
@Service
public class MoonBankService {
    private final MoonAcRepo repo;
    private final UserRepo userRepo;

    public MoonBankService(MoonAcRepo repo, UserRepo userRepo) {
        this.repo = repo;
        this.userRepo = userRepo;
    }

    /**
     * Finds all accounts from the database
     *
     * @return list of {@link MoonAc} accounts only admin can access them*/
    public List<MoonAc> getAllAccounts() {
        return repo.findAll();
    }

    /**
     * Find a particular account by account id
     * @param id for finding account in database
     * @return account details based on the id
     * @throws UsernameNotFoundException if no account is present with given id*/
    public MoonAc findAccountById(int id){
        return repo.findById(id).orElseThrow(() ->
                new UsernameNotFoundException("No account found with id: " + id));
    }

    /**
     * Find an account by account number
     * @param acNum for finding account in database
     * @return account details based on the account number
     * @throws UsernameNotFoundException if no account is present with given id*/
    public MoonAc findAccountByAcNumber(String acNum){
        return repo.findByAccountNumber(acNum).orElseThrow(() ->
                new UsernameNotFoundException("No account found with account number: " + acNum));
    }

    /**
     * Create Account
     *
     * @param acDetails for creating account.
     * @return created message and account details
     * @throws ResponseStatusException if there is account present with existing details, or user details is not present*/
    @Transactional
    public MoonAc createAccount(UserDetails userDetails, AccountRequest acDetails){
        if(repo.findByGovernmentID(acDetails.getGovernmentID()) != null){
            throw new ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT, "Account already exists with given Government ID");
        }
        UserInfo user = userRepo.findByEmail(userDetails.getUsername()).orElseThrow(() ->
                new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "User not found"));
        long length = repo.count();
        MoonAc newAc = MapperDto.convertToAC(acDetails);
        newAc.setAccountNumber("MOON"+ String.format("%09d", (length + 1)));
        user.setMoonAc(newAc);
        UserInfo userInfo = userRepo.save(user);
        return userInfo.getMoonAc();
    }

    /**
     * Copies property values from the user to the database, ignore any properties in the request is null.
     * @param acDetails object which contains new values
     * @return updated account details
     * @throws UsernameNotFoundException if no user found with the details */
    @Transactional
    public MoonAc updateAccountDetails(UserDetails userDetails, AccountRequest acDetails){
        UserInfo user = userRepo.findByEmail(userDetails.getUsername()).orElseThrow(() ->
                new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "User not found"));
        MoonAc ac = user.getMoonAc();
        if(ac == null){
            throw new UsernameNotFoundException("No user account found to update the details.");
        }
        MoonAc ac2 = MapperDto.convertToAC(acDetails);
        copyNonNullProperties(ac2, ac);
        return repo.save(ac);
    }

    /**
     * Copies property values from a source object to a target object, ignore any properties in the source that are null.
     *
     * @param source object contains new values
     * @param target existing object that will receive the updates
     * @throws RuntimeException if an error occurs during method executing
     */
    public static <T> void copyNonNullProperties(T source, T target){
        java.beans.BeanInfo beanInfo;
        try {
            beanInfo = java.beans.Introspector.getBeanInfo(source.getClass());
            for (java.beans.PropertyDescriptor propertyDescriptor : beanInfo.getPropertyDescriptors()) {
                Object value = propertyDescriptor.getReadMethod().invoke(source);
                if (value != null && propertyDescriptor.getWriteMethod() != null) {
                    propertyDescriptor.getWriteMethod().invoke(target, value);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to copy properties", e);
        }
    }

    /**
     * Get bank account details
     * @param userDetails which contains about login holder details we get account from that
     * @return Bank details about log in person*/
    public String getBankAccountDetails(UserDetails userDetails){
        UserInfo user = userRepo.findByEmail(userDetails.getUsername()).orElseThrow(() ->
                new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "User not found"));
        MoonAc ac = user.getMoonAc();
        return "Account Holder name: " + ac.getFullName()
                + "\nDate of birth:" + ac.getDOB()
                + "\nAccount Number: " + ac.getAccountNumber()
                + "\nAccount Balance: " + ac.getBalance()
                + "\nAddress: " + ac.getAddress()
                + "\nCreated At: " + ac.getAccountCreatedDate();
    }
}
