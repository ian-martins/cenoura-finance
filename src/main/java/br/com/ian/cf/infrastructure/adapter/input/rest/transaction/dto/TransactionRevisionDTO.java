package br.com.ian.cf.infrastructure.adapter.input.rest.transaction.dto;

import java.time.Instant;

public record TransactionRevisionDTO(Instant recordedAt, TransactionResponseDTO transaction) {}
