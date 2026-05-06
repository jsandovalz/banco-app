package com.bank.dto;

public record ClientResponseDTO(
        Long id,
        String name,
        String gender,
        Integer age,
        String identification,
        String address,
        String phone,
        String clientId,
        Boolean status
) {}
