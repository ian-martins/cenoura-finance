package br.com.ian.cf.infrastructure.adapter.output.persistence.postgres;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

@MappedSuperclass
abstract class TransactionFields {
    Long revision;
    String source;
    @Column(nullable = false)
    BigDecimal amount;
    @Column(nullable = false)
    String currency;
    @Column(nullable = false)
    String type;
    LocalDate date;
    @Column(nullable = false)
    String status;
    String description;
    @Column(name = "original_transaction_id")
    UUID originalTransactionId;
}
