package com.bank.service.impl;

import com.bank.dto.TransactionRequestDTO;
import com.bank.dto.TransactionResponseDTO;
import com.bank.entity.Account;
import com.bank.entity.Transaction;
import com.bank.entity.TransactionType;
import com.bank.exception.ResourceNotFoundException;
import com.bank.mapper.TransactionMapper;
import com.bank.repository.AccountRepository;
import com.bank.repository.TransactionRepository;
import com.bank.service.TransactionService;
import com.bank.strategy.TransactionStrategy;
import com.bank.strategy.TransactionStrategyFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final TransactionMapper transactionMapper;
    private final TransactionStrategyFactory strategyFactory;

    @Override
    public TransactionResponseDTO register(TransactionRequestDTO dto) {
        Account account = accountRepository.findByAccountNumber(dto.accountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada: " + dto.accountNumber()));

        //Strategy pattern: each type applies its own logic
        TransactionStrategy strategy = strategyFactory.of(dto.transactionType());
        BigDecimal newBalance = strategy.apply(account, dto.amount());

        // By convention: credit positive, debit negative in the amount field of the transaction
        BigDecimal registeredAmount = dto.transactionType() == TransactionType.RETIRO
                ? dto.amount().negate()
                : dto.amount();

        Transaction transaction = Transaction.builder()
                .date(LocalDateTime.now())
                .transactionType(dto.transactionType())
                .amount(registeredAmount)
                .balance(newBalance)
                .account(account)
                .build();
        accountRepository.save(account);
        return transactionMapper.toResponse(transactionRepository.save(transaction));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponseDTO> list() {
        return transactionRepository.findAll().stream()
                .map(transactionMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponseDTO> listByAccount(String accountNumber) {
        return transactionRepository.findByAccountAccountNumberOrderByDateDesc(accountNumber).stream()
                .map(transactionMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TransactionResponseDTO findById(Long id) {
        return transactionRepository.findById(id)
                .map(transactionMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento no encontrado: " + id));
    }

    @Override
    public void delete(Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento no encontrado: " + id));
        transactionRepository.delete(transaction);
    }
}
