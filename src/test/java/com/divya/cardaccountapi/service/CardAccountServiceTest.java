package com.divya.cardaccountapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.divya.cardaccountapi.exception.BusinessRuleException;
import com.divya.cardaccountapi.model.CardAccount;
import com.divya.cardaccountapi.repository.CardAccountRepository;

@ExtendWith(MockitoExtension.class)
class CardAccountServiceTest {

    @Mock
    private CardAccountRepository repository;

    @InjectMocks
    private CardAccountService service;

    private CardAccount account(Long id, String balance, String status) {
        return new CardAccount(id, "Holder " + id, "**** **** **** 0000", new BigDecimal(balance), status);
    }

    @Test
    void transfer_movesMoneyBetweenAccounts() {
        CardAccount from = account(1L, "500.00", "ACTIVE");
        CardAccount to = account(2L, "100.00", "ACTIVE");
        when(repository.findById(1L)).thenReturn(Optional.of(from));
        when(repository.findById(2L)).thenReturn(Optional.of(to));

        service.transfer(1L, 2L, new BigDecimal("200.00"));

        assertEquals(new BigDecimal("300.00"), from.getBalance());
        assertEquals(new BigDecimal("300.00"), to.getBalance());
    }

    @Test
    void transfer_failsWhenBalanceIsTooLow() {
        CardAccount from = account(1L, "50.00", "ACTIVE");
        CardAccount to = account(2L, "100.00", "ACTIVE");
        when(repository.findById(1L)).thenReturn(Optional.of(from));
        when(repository.findById(2L)).thenReturn(Optional.of(to));

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> service.transfer(1L, 2L, new BigDecimal("200.00")));

        assertEquals("Insufficient balance", ex.getMessage());
        assertEquals(new BigDecimal("50.00"), from.getBalance());
        assertEquals(new BigDecimal("100.00"), to.getBalance());
    }

    @Test
    void closeAccount_failsWhenAccountIsAlreadyClosed(){
        CardAccount account = account(1L, "0.00","CLOSED");
        when(repository.findById(1L)).thenReturn(Optional.of(account));
        BusinessRuleException ex =assertThrows(BusinessRuleException.class,
            () -> service.closeAccount(1L));        
        assertEquals("Account is already closed",ex.getMessage());        
    }

    @Test
    void closeAccount_failsWhenAccountHasABalance(){
        CardAccount account = account(1L, "500.00","ACTIVE");
        when(repository.findById(1L)).thenReturn(Optional.of(account));
        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
            () -> service.closeAccount(1L));
        assertEquals("Account has a balance, cannot be closed",ex.getMessage());
    }

    @Test
    void closeAccount_closesAccount(){
        CardAccount account =account(1L,"0.00","ACTIVE");
        when(repository.findById(1L)).thenReturn(Optional.of(account));
        CardAccount result = service.closeAccount(1L);
        assertEquals(account, result);
        assertEquals("CLOSED", result.getStatus());
    }

    @Test
    void closeAccount_closesAccountWhenBalanceIsZeroWithoutDecimals(){
        CardAccount account = account(1L, "0","ACTIVE");
        when(repository.findById(1L)).thenReturn(Optional.of(account));
        CardAccount result = service.closeAccount(1L);
        assertEquals(account, result);
        assertEquals("CLOSED", result.getStatus());
    }

    @Test
    void closeAccount_statusUnchangedAfterAFailure(){
        CardAccount account = account(1L, "500.00","ACTIVE");
        when(repository.findById(1L)).thenReturn(Optional.of(account));
        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
            () -> service.closeAccount(1L));
        assertEquals("ACTIVE", account.getStatus());
        assertEquals("500.00", account.getBalance().toString());
    }

}