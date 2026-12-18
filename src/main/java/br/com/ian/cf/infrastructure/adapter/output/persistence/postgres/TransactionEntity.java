package br.com.ian.cf.infrastructure.adapter.output.persistence.postgres;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(name = "transactions", indexes = @Index(name = "idx_transaction_original", columnList = "original_transaction_id"))
public class TransactionEntity extends TransactionFields {
    @Id
    UUID id;
}
