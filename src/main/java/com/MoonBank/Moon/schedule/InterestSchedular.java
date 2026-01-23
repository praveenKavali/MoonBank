package com.MoonBank.Moon.schedule;

import com.MoonBank.Moon.account.entity.MoonAc;
import com.MoonBank.Moon.account.repository.MoonAcRepo;
import com.MoonBank.Moon.transaction.entity.Operation;
import com.MoonBank.Moon.transaction.entity.TransactionHistory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * InterestSchedular It gives interest to all bank accounts which has minimum balance of 10000. It gives 2.5% interest to
 * all banks accounts.*/
@Service
public class InterestSchedular {

    @Autowired
    private MoonAcRepo repo;

    /**
     * <p>
     * First it fetches all bank accounts and filter them(which has minimum 10000). then calculate the interest(0.025%)
     * with all eligible accounts then add that amount to the accounts then save them.
     * It will calculate the interest and deposit that money to all accounts on first day of the month on 12.00 PM(noon)*/
    @Scheduled(cron = "0 0 12 1 1/1 ?")
    public void calculateInterest() {
        List<MoonAc> accounts = repo.findAll();
        accounts.stream().filter(ac -> ac.getBalance() >= 10000).forEach(
                 ac -> {
                    double interest = ac.getBalance() * 0.025;
                     TransactionHistory history = TransactionHistory.builder()
                                     .amount(interest)
                                             .operation(Operation.DEPOSIT)
                                                     .accountNumber(ac.getAccountNumber())
                                                             .moonAc(ac)
                                                                     .build();
                     ac.addTransaction(history);
                    ac.setBalance(ac.getBalance() + interest);
                    repo.save(ac);
        });
    }
}
