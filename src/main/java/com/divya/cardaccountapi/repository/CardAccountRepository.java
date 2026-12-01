package com.divya.cardaccountapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.divya.cardaccountapi.model.CardAccount;

public interface CardAccountRepository extends JpaRepository<CardAccount, Long> {
}