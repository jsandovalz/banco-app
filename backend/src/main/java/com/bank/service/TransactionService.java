package com.bank.service;

import com.bank.dto.TransactionRequestDTO;
import com.bank.dto.TransactionResponseDTO;

import java.util.List;

public interface TransactionService {
    TransactionResponseDTO register(TransactionRequestDTO dto);
    List<TransactionResponseDTO> list();
    List<TransactionResponseDTO> listByAccount(String accountNumber);
    TransactionResponseDTO findById(Long id);
    void delete(Long id);
}
