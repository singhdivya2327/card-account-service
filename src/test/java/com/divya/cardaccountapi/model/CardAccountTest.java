package com.divya.cardaccountapi.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class CardAccountTest {

    @Test
    void balanceCanBeReducedBySubtracting() {
        CardAccount account = new CardAccount(1L, "Asha Rao", "**** **** **** 1234", new BigDecimal("500.00"), "ACTIVE");

        account.setBalance(account.getBalance().subtract(new BigDecimal("200.00")));

        assertEquals(new BigDecimal("300.00"), account.getBalance());
    }
}