package com.MoonBank.Moon.account.entity;

import com.MoonBank.Moon.transaction.entity.TransactionHistory;
import com.MoonBank.Moon.user.entity.UserInfo;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Account information
 * <p>
 * A bank account has many fields like name, date of birth, Aadhaar etc. I tried to add as many fields as possible.
 * Here you don't need to provide all of them or provide original details it just to make it look like Bank Account I add
 * those fields.
 * It has {@link OneToOne} mapping with {@link UserInfo}. So one user can have one account.*/
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MoonAc {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String fullName;
    @Min(value = 0, message = "Balance cannot be negative")
    private double balance;
    @Column(unique = true, nullable = false)
    private String accountNumber;
    @Column(name = "dateOfBirth", columnDefinition = "DATE")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate DOB;
    @Column(unique = true, nullable = false)
    private String governmentID;
    @Column(name = "created_at", columnDefinition = "DATE")
    private LocalDate accountCreatedDate;
    private String address;
    @OneToOne(mappedBy = "moonAc")
    @JsonIgnore
    private UserInfo userInfo;
    @OneToMany(mappedBy = "moonAc", cascade = CascadeType.ALL)
    private List<TransactionHistory> transactionHistories = new ArrayList<>();

    @PrePersist
    public void prePersist(){
        this.accountCreatedDate = LocalDate.now();
    }

    public void addTransaction(TransactionHistory history){
        this.transactionHistories.add(history);
        history.setMoonAc(this);
    }

}
