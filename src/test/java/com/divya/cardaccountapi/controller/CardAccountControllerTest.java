package com.divya.cardaccountapi.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.divya.cardaccountapi.model.CardAccount;
import com.divya.cardaccountapi.service.CardAccountService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import org.springframework.http.MediaType;
import com.divya.cardaccountapi.exception.BusinessRuleException;

@WebMvcTest(CardAccountController.class)
@AutoConfigureMockMvc(addFilters = false)
class CardAccountControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockitoBean
        private CardAccountService service;

        @Test
        void getById_returnsTheAccountAsJson() throws Exception {
                CardAccount account = new CardAccount(1L, "Asha Rao", "**** **** **** 1234", new BigDecimal("2500.00"),
                                "ACTIVE");
                when(service.getCardAccountById(1L)).thenReturn(Optional.of(account));

                mockMvc.perform(get("/accounts/1"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.holderName").value("Asha Rao"))
                                .andExpect(jsonPath("$.status").value("ACTIVE"));
        }

        @Test
        void getById_returns404WithAMessageWhenTheAccountIsMissing() throws Exception {
                when(service.getCardAccountById(99L)).thenReturn(Optional.empty());

                mockMvc.perform(get("/accounts/99"))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.status").value(404))
                                .andExpect(jsonPath("$.message").value("Account not found with id: 99"));
        }

        @Test
        void create_returns400WithFieldErrorsForAnInvalidBody() throws Exception {
                String body = "{\"holderName\":\"\",\"maskedCardNumber\":\"x\",\"balance\":-5}";

                mockMvc.perform(post("/accounts")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error").value("Validation failed"))
                                .andExpect(jsonPath("$.fieldErrors.holderName").value("must not be blank"))
                                .andExpect(jsonPath("$.fieldErrors.balance")
                                                .value("must be greater than or equal to 0"));

                verify(service, never()).createCardAccount(any(), any(), any());
        }

        @Test
        void transfer_returns422WhenABusinessRuleIsBroken() throws Exception {
                when(service.transfer(any(), any(), any()))
                                .thenThrow(new BusinessRuleException("Insufficient balance"));
                String body = "{\"fromId\":1,\"toId\":2,\"amount\":500.00}";

                mockMvc.perform(post("/accounts/transfer")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body))
                                .andExpect(status().is(422))
                                .andExpect(jsonPath("$.error").value("Business rule violated"))
                                .andExpect(jsonPath("$.message").value("Insufficient balance"));
        }

        @Test
        void create_returns415WhenContentTypeIsMissing() throws Exception {
                mockMvc.perform(post("/accounts").content("{\"holderName\":\"Asha\"}"))
                                .andExpect(status().isUnsupportedMediaType());
        }

        @Test   
        void create_returns201WithTheCreatedAccount() throws Exception {
                CardAccount created = new CardAccount(4L, "Asha", "**** **** **** 1234", new BigDecimal("100.00"),
                                "ACTIVE");
                when(service.createCardAccount(any(), any(), any())).thenReturn(created);
                String body = "{\"holderName\":\"Asha\",\"maskedCardNumber\":\"**** **** **** 1234\",\"balance\":100.00}";

                mockMvc.perform(post("/accounts")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").value(4))
                                .andExpect(jsonPath("$.holderName").value("Asha"))
                                .andExpect(jsonPath("$.status").value("ACTIVE"));
        }
}