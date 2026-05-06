package com.bank.service;

import com.bank.dto.ReportDTO;

import java.time.LocalDate;

public interface ReportService {
    ReportDTO.StatusAcountResponse generate(String clientId, LocalDate from, LocalDate to);
    byte[] generatePdf(String clientId, LocalDate from, LocalDate to);
}