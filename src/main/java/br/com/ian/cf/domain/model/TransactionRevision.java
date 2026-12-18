package br.com.ian.cf.domain.model;

import java.time.Instant;

public record TransactionRevision(Transaction transaction, Instant recordedAt) {}
