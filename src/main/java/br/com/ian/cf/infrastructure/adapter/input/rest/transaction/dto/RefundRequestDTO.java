package br.com.ian.cf.infrastructure.adapter.input.rest.transaction.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RefundRequestDTO(BigDecimal amount, LocalDate date) {}
