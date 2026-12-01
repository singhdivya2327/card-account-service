package com.divya.cardaccountapi.config;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.divya.cardaccountapi.model.CardAccount;
import com.divya.cardaccountapi.repository.CardAccountRepository;

@Component
public class DataSeeder implements CommandLineRunner {

    private final CardAccountRepository repository;

    public DataSeeder(CardAccountRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            repository.saveAll(List.of(
                new CardAccount(null, "Asha Rao", "**** **** **** 1234", new BigDecimal("2500.00"), "ACTIVE"),
                new CardAccount(null, "Ravi Kumar", "**** **** **** 5678", new BigDecimal("320.50"), "ACTIVE"),
                new CardAccount(null, "Meena Iyer", "**** **** **** 9012", new BigDecimal("0.00"), "BLOCKED")
            ));
        }
    }
}