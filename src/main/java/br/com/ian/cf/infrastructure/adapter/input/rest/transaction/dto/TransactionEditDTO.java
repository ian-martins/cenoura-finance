package br.com.ian.cf.infrastructure.adapter.input.rest.transaction.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import br.com.ian.cf.domain.enums.TransactionType;

public record TransactionEditDTO(Long expectedVersion, BigDecimal amount, String currency,
        TransactionType type, String description, LocalDate date) {}
