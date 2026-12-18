package br.com.ian.cf.infrastructure.adapter.input.rest.transaction.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record TransactionResponseDTO(UUID id, BigDecimal amount, String currency, String type,
        LocalDate date, String status, String description, UUID originalTransactionId, long version, String source) {}
