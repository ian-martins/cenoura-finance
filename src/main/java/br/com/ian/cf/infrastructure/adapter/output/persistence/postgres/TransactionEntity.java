package br.com.ian.cf.infrastructure.adapter.output.persistence.postgres;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(name = "transactions", indexes = @Index(name = "idx_transaction_original", columnList = "original_transaction_id"))
public class TransactionEntity {
    @Id
    UUID id;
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
