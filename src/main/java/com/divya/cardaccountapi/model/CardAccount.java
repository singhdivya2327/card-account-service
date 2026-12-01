package com.divya.cardaccountapi.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "card_accounts")
public class CardAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;                  // unique identifier

    @Column(nullable = false, length = 100)
    private String holderName;        // name of the card holder

    @Column(nullable = false, length = 25)
    private String maskedCardNumber;  // something like **** **** **** 1234, never a full number

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;       // use BigDecimal for money, never double

    @Column(nullable = false, length = 10)
    private String status;            // ACTIVE, BLOCKED, or CLOSED for now

    protected CardAccount() {
        // required by JPA
    }

    public CardAccount(Long id, String holderName, String maskedCardNumber, BigDecimal balance, String status) {
        this.id = id;
        this.holderName = holderName;
        this.maskedCardNumber = maskedCardNumber;
        this.balance = balance;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getHolderName() {
        return holderName;
    }

    public void setHolderName(String holderName) {
        this.holderName = holderName;
    }

    public String getMaskedCardNumber() {
        return maskedCardNumber;
    }

    public void setMaskedCardNumber(String maskedCardNumber) {
        this.maskedCardNumber = maskedCardNumber;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}