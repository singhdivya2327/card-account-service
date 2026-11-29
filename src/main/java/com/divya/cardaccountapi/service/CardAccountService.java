package com.divya.cardaccountapi.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.divya.cardaccountapi.model.CardAccount;
import com.divya.cardaccountapi.repository.CardAccountRepository;

@Service
public class CardAccountService {

    private final CardAccountRepository cardAccountRepository;

    public CardAccountService(CardAccountRepository cardAccountRepository) {
        this.cardAccountRepository = cardAccountRepository;
    }

    public List<CardAccount> getAllCardAccounts() {
        return cardAccountRepository.findAll();
    }

    public Optional<CardAccount> getCardAccountById(Long id) {
        return cardAccountRepository.findById(id);
    }

    public CardAccount createCardAccount(String holderName, String maskedCardNumber, BigDecimal balance) {
        CardAccount account = new CardAccount(null, holderName, maskedCardNumber, balance, "ACTIVE");
        return cardAccountRepository.save(account);
    }
}