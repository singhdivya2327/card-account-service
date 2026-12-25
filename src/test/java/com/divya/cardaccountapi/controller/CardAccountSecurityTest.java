package com.divya.cardaccountapi.controller;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.divya.cardaccountapi.config.SecurityConfig;
import com.divya.cardaccountapi.model.CardAccount;
import com.divya.cardaccountapi.service.CardAccountService;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import org.springframework.http.MediaType;

@WebMvcTest(CardAccountController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = "app.jwt.secret=test-only-secret-at-least-32-characters")
class CardAccountSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CardAccountService service;

    @Test
    void getById_returns401WithoutAToken() throws Exception {
        mockMvc.perform(get("/accounts/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getById_returns403WithOnlyTheWriteScope() throws Exception {
        mockMvc.perform(get("/accounts/1")
                .with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_accounts.write"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void getById_returns200WithTheReadScope() throws Exception {
        CardAccount account = new CardAccount(1L, "Asha Rao", "**** **** **** 1234", new BigDecimal("2500.00"),
                "ACTIVE");
        when(service.getCardAccountById(1L)).thenReturn(Optional.of(account));

        mockMvc.perform(get("/accounts/1")
                .with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_accounts.read"))))
                .andExpect(status().isOk());
    }

    @Test
    void transfer_returns403WithOnlyTheReadScope() throws Exception {
        mockMvc.perform(post("/accounts/transfer")
                .with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_accounts.read")))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"fromId\":1,\"toId\":2,\"amount\":100.00}"))
                .andExpect(status().isForbidden());

        verify(service, never()).transfer(any(), any(), any());
    }

    @Test
    void transfer_returns200WithTheWriteScope() throws Exception {
        mockMvc.perform(post("/accounts/transfer")
                .with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_accounts.write")))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"fromId\":1,\"toId\":2,\"amount\":100.00}"))
                .andExpect(status().isOk());
    }

    @Test
    void actuatorInfo_returns401WithoutAToken() throws Exception {
        mockMvc.perform(get("/actuator/info"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void actuatorHealth_isOpenWithoutAToken() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(result -> assertNotEquals(401, result.getResponse().getStatus()));
    }

    @Test
    void actuatorReadiness_isOpenWithoutAToken() throws Exception {
        mockMvc.perform(get("/actuator/health/readiness"))
                .andExpect(result -> assertNotEquals(401, result.getResponse().getStatus()));
    }
}