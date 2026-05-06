package com.bank.controller;

import com.bank.dto.TransactionRequestDTO;
import com.bank.dto.TransactionResponseDTO;
import com.bank.entity.TransactionType;
import com.bank.exception.BalanceNotFoundException;
import com.bank.service.TransactionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = TransactionController.class)
@DisplayName("TransactionController (slice MockMvc)")
public class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean private TransactionService transactionService;

    @Autowired private ObjectMapper mapper;

    @Test
    @DisplayName("POST /movimientos retorna 400 cuando el RETIRO falla por saldo no disponible")
    void POST_transaction_return_400_and_message_insufficient_funds() throws Exception {
        when(transactionService.register(any())).thenThrow(new BalanceNotFoundException());

        TransactionRequestDTO request = new TransactionRequestDTO("478758", TransactionType.RETIRO,
                new BigDecimal("1000"));
        mockMvc.perform(post("/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Saldo no disponible"));
    }

    @Test
    @DisplayName("POST /movimientos crea un DEPOSITO valido y retorna 201 con el saldo actualizado")
    void POST_transaction_ok() throws Exception {
        TransactionResponseDTO response = new TransactionResponseDTO(1L, LocalDateTime.now(),
                TransactionType.DEPOSITO, new BigDecimal("600"), new BigDecimal("700"), "225487");

        when(transactionService.register(any())).thenReturn(response);
        TransactionRequestDTO request = new TransactionRequestDTO("225487", TransactionType.DEPOSITO,
                new BigDecimal("600"));

        mockMvc.perform(post("/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.balance").value(700));
    }
}
