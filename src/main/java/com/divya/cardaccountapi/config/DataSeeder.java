package com.divya.cardaccountapi.config;

import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.divya.cardaccountapi.model.CardAccount;
import com.divya.cardaccountapi.repository.CardAccountRepository;

@Component
@Profile("dev")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final CardAccountRepository repository;

    public DataSeeder(CardAccountRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        log.info("DataSeeder running");
        if (repository.count() == 0) {
            repository.saveAll(List.of(
                new CardAccount(null, "Asha Rao", "**** **** **** 1234", new BigDecimal("2500.00"), "ACTIVE"),
                new CardAccount(null, "Ravi Kumar", "**** **** **** 5678", new BigDecimal("320.50"), "ACTIVE"),
                new CardAccount(null, "Meena Iyer", "**** **** **** 9012", new BigDecimal("0.00"), "BLOCKED")
            ));
        }
    }
}