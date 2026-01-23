package com.MoonBank.Moon.transaction.entity;

import com.MoonBank.Moon.account.entity.MoonAc;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * TransactionHistory this where transactions and their history store in database*/
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class TransactionHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Enumerated(EnumType.STRING)
    private Operation operation;
    private double amount;
    private LocalDate date;
    private LocalTime time;
    private String accountNumber;
    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    @JoinColumn()
    private MoonAc moonAc;

    @PrePersist
    public void prePersist(){
        this.date = LocalDate.now();
        this.time = LocalTime.now();
    }
}
