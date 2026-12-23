package com.divya.cardaccountapi.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.divya.cardaccountapi.exception.AccountNotFoundException;
import com.divya.cardaccountapi.exception.BusinessRuleException;
import com.divya.cardaccountapi.model.CardAccount;
import com.divya.cardaccountapi.repository.CardAccountRepository;

import jakarta.transaction.Transactional;

@Service
public class CardAccountService {

    private final CardAccountRepository cardAccountRepository;

    public CardAccountService(CardAccountRepository cardAccountRepository) {
        this.cardAccountRepository = cardAccountRepository;
    }

    public Page<CardAccount> getAllCardAccounts(Pageable pageable) {
        return cardAccountRepository.findAll(pageable);
    }

    public Optional<CardAccount> getCardAccountById(Long id) {
        return cardAccountRepository.findById(id);
    }

    public CardAccount createCardAccount(String holderName, String maskedCardNumber, BigDecimal balance) {
        CardAccount account = new CardAccount(null, holderName, maskedCardNumber, balance, "ACTIVE");
        return cardAccountRepository.save(account);
    }

    @Transactional
    public List<CardAccount> transfer(Long fromId, Long toId, BigDecimal amount) {
        if (fromId.equals(toId)) {
            throw new BusinessRuleException("Cannot transfer to the same account");
        }
        CardAccount from = cardAccountRepository.findById(fromId)
                .orElseThrow(() -> new AccountNotFoundException(fromId));
        CardAccount to = cardAccountRepository.findById(toId)
                .orElseThrow(() -> new AccountNotFoundException(toId));

        if (!"ACTIVE".equals(from.getStatus()) || !"ACTIVE".equals(to.getStatus())) {
            throw new BusinessRuleException("Both accounts must be ACTIVE");
        }
        if (from.getBalance().compareTo(amount) < 0) {
            throw new BusinessRuleException("Insufficient balance");
        }

        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));
        return List.of(from, to);
    }

    @Transactional
    public CardAccount closeAccount(Long id){
        CardAccount account = cardAccountRepository.findById(id)
        .orElseThrow(() -> new AccountNotFoundException(id));
        if("CLOSED".equals(account.getStatus())){
            throw new BusinessRuleException("Account is already closed");
        }
        if (account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new BusinessRuleException("Account has a balance, cannot be closed");
        }
        account.setStatus("CLOSED");
        return account;

    }
}