package com.bank.service;

import com.bank.dto.ClientRequestDTO;
import com.bank.dto.ClientResponseDTO;

import java.util.List;

public interface ClientService {
    ClientResponseDTO create(ClientRequestDTO dto);
    ClientResponseDTO update(String clientId, ClientRequestDTO dto);
    ClientResponseDTO patch(String clientId, ClientRequestDTO dto);
    void delete(String clientId);
    ClientResponseDTO findByClientId(String clientId);
    List<ClientResponseDTO> list();
}
