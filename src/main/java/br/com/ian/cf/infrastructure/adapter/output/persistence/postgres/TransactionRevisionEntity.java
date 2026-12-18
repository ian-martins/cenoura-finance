package br.com.ian.cf.infrastructure.adapter.output.persistence.postgres;

import java.time.Instant;
import java.util.UUID;
import jakarta.persistence.*;

@Entity
@Table(name = "transaction_revisions", uniqueConstraints =
        @UniqueConstraint(columnNames = {"transaction_id", "revision"}))
public class TransactionRevisionEntity extends TransactionFields {
    @Id
    UUID id;
    @Column(name = "transaction_id", nullable = false)
    UUID transactionId;
    Instant recordedAt;
}
