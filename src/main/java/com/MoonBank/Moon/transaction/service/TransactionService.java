package com.MoonBank.Moon.transaction.service;

import com.MoonBank.Moon.account.entity.MoonAc;
import com.MoonBank.Moon.account.repository.MoonAcRepo;
import com.MoonBank.Moon.transaction.Mapper.AccountToTransaction;
import com.MoonBank.Moon.transaction.dto.AmountNeedToBeTransfer;
import com.MoonBank.Moon.transaction.dto.AdminInitiateB2B;
import com.MoonBank.Moon.transaction.dto.UserInitiateB2B;
import com.MoonBank.Moon.transaction.entity.Operation;
import com.MoonBank.Moon.transaction.entity.TransactionHistory;
import com.MoonBank.Moon.transaction.repository.TransactionRepo;
import com.MoonBank.Moon.user.entity.UserInfo;
import com.MoonBank.Moon.user.repository.UserRepo;
import jakarta.transaction.Transactional;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class TransactionService {
    private TransactionRepo repo;
    private MoonAcRepo moonAcRepo;
    private UserRepo userRepo;

    public TransactionService(TransactionRepo repo, MoonAcRepo moonAcRepo, UserRepo userRepo){
        this.repo = repo;
        this.moonAcRepo = moonAcRepo;
        this.userRepo = userRepo;
    }

    /**
     * Retrieves the all transactions that are stored in database only admin has access to this method*/
    @Transactional(Transactional.TxType.SUPPORTS)
    public List<TransactionHistory> allTransactions(){
        return repo.findAll();
    }

    /**
     * Find transaction based on the id
     * @param id to find that transaction from database
     * @return TransactionHistory of that particular transaction
     * @throws UsernameNotFoundException if no transaction present with the given id.*/
    @Transactional(Transactional.TxType.SUPPORTS)
    public TransactionHistory findTransactionById(int id){
        return repo.findById(id).orElseThrow(() ->
                new UsernameNotFoundException("No transaction present with given id: " + id));
    }

    /**
     * Withdraw amount from them account.
     * <p>
     * To withdraw amount from account you have to provide amount. here it check if the amount you enter is less than
     * balance(if amount is greater than balance it cannot withdraw from the account).
     * @param userDetails after you log in Spring has your {@link UserDetails} so it check for that username from the
     * database and get the account added to that userDetails. then check for balance withdraw.
     * @param request it contains amount that need to be withdrawn.
     * @return moon account details after withdraw
     * @throws ResponseStatusException if you are not log in to the server or there is no account present to that user
     * @throws RuntimeException if enter amount is less than zero ot amount is greater than balance
     * */
    public MoonAc withdrawMoney(UserDetails userDetails, AmountNeedToBeTransfer request){
        UserInfo user = userRepo.findByEmail(userDetails.getUsername()).orElseThrow(() ->
                new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "User not found"));
        MoonAc ac = user.getMoonAc();
        if(ac == null){
            throw new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "account not found");
        }
        if(request.getAmount() < 0 || ac.getBalance() < request.getAmount()){
            throw new RuntimeException("User has an amount of " + ac.getBalance() + ". you want to withdraw " + request.getAmount() +".");
        }
        TransactionHistory newTransaction = new TransactionHistory();
        newTransaction.setAmount(request.getAmount());
        newTransaction.setOperation(Operation.WITHDRAW);
        newTransaction.setAccountNumber(ac.getAccountNumber());
        ac.addTransaction(newTransaction);
        ac.setBalance(ac.getBalance() - request.getAmount());
        return moonAcRepo.save(ac);
    }

    /**
     * Deposit amount to them account.
     * <p>
     * To deposit amount to account you have to provide amount. here it check if the amount you enter is less than
     * zero(It cannot proceed the deposit throw error).
     * @param userDetails after you log in Spring has your {@link UserDetails} so it check for that username from the
     * database and get the account added to that userDetails. then check for balance withdraw.
     * @param request it contains amount that need to be deposited
     * @return moon account details after withdraw
     * @throws ResponseStatusException if you are not log in to the server or there is no account present to that user
     * @throws RuntimeException if enter amount is less than zero.
     * */
    public MoonAc depositMoney(UserDetails userDetails, AmountNeedToBeTransfer request){
        UserInfo user = userRepo.findByEmail(userDetails.getUsername()).orElseThrow(() ->
                new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "User not found"));
        MoonAc ac = user.getMoonAc();
        if(ac == null){
            throw new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "account not found");
        }
        if(request.getAmount() < 0){
            throw new RuntimeException("Amount is less than zero, deposit is not possible");
        }
        TransactionHistory newTransaction = new TransactionHistory();
        newTransaction.setAmount(request.getAmount());
        newTransaction.setOperation(Operation.DEPOSIT);
        newTransaction.setAccountNumber(ac.getAccountNumber());
        ac.addTransaction(newTransaction);
        ac.setBalance(ac.getBalance() + request.getAmount());
        return moonAcRepo.save(ac);
    }

    /**
     * Bank to bank transfer
     * <p>
     * It can transfer money from log in user(The user currently logged in) to the entered account number.
     * To make to transfer more smoothly it user methods {@link TransactionService class deposit method and withdraw method}
     * @param userDetails after you log in Spring has your {@link UserDetails} so it check for that username from the
     * database and get the account added to that userDetails. then check for balance withdraw.
     * @param request it contains amount that need to be deposited and account number
     * @return a message that says successfully transfer the money or the reason why transaction fails
     * @throws ResponseStatusException if you are not log in with the existing user details
     * @throws UsernameNotFoundException if there is no account present with provided username.*/
    public String bankToBank(UserDetails userDetails, UserInitiateB2B request){
        UserInfo user = userRepo.findByEmail(userDetails.getUsername()).orElseThrow(() ->
                new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "User not found"));
        MoonAc transferAccount = moonAcRepo.findByAccountNumber(request.getAccountNumber()).orElseThrow(() ->
                new UsernameNotFoundException("No account present with account number: " + request.getAccountNumber()));
        withdrawMoney(userDetails, AccountToTransaction.userToTransation(request));
        UserDetails userDetails1 = transferAccount.getUserInfo();
        depositMoney(userDetails1, AccountToTransaction.userToTransation(request));
        return "Amount " + request.getAmount() + " debited from " + user.getMoonAc().getAccountNumber() + " new amount: " + user.getMoonAc().getBalance()
                + ". \nAmount " + request.getAmount() + " credited to " + transferAccount.getAccountNumber() + " new amount: " + transferAccount.getBalance();
    }
    /**
     * ADMIN can access this method
     * <p>
     * It takes AdminInitiateB2B which contains 2 account details and amount. It takes money from account one and
     * transfer it to account two.
     * @param request contains account number of two accounts and money.
     * @return a message if transaction is completed successfully.
     * @throws UsernameNotFoundException if no account found with given accounts numbers.*/
    public String bankToBankAdmin(AdminInitiateB2B request){
        MoonAc ac = moonAcRepo.findByAccountNumber(request.getAcNumber1()).orElseThrow(() ->
                new UsernameNotFoundException("No account found with account Number " + request.getAcNumber1()));
        UserDetails userDetails = ac.getUserInfo();
        MoonAc ac1 = moonAcRepo.findByAccountNumber(request.getAcNumber2()).orElseThrow(() ->
                new UsernameNotFoundException("No account found with account Number " + request.getAcNumber2()));
        UserDetails userDetails1 = ac1.getUserInfo();
        withdrawMoney(userDetails, AccountToTransaction.adminToTransaction(request));
        depositMoney(userDetails1, AccountToTransaction.adminToTransaction(request));
        return "Amount " + request.getAmount() + " debited from " + ac.getAccountNumber() + " new amount: " + ac.getBalance()
                + ". \nAmount " + request.getAmount() + " credited to " + ac1.getAccountNumber() + " new amount: " + ac1.getBalance();
    }
}
