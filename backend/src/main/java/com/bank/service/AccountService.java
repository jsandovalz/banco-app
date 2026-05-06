package com.bank.service;

import com.bank.dto.AccountRequestDTO;
import com.bank.dto.AccountResponseDTO;

import java.util.List;

public interface AccountService {
    AccountResponseDTO create(AccountRequestDTO dto);
    AccountResponseDTO update(String accountNumber, AccountRequestDTO dto);
    AccountResponseDTO patchStatus(String accountNumber, Boolean status);
    void delete(String accountNumber);
    AccountResponseDTO find(String accountNumber);
    List<AccountResponseDTO> list();
    List<AccountResponseDTO> listByClient(String clientId);
}
