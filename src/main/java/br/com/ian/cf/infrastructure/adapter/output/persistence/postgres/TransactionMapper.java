package br.com.ian.cf.infrastructure.adapter.output.persistence.postgres;

import java.util.Currency;
import br.com.ian.cf.domain.enums.TransactionSource;

import br.com.ian.cf.domain.enums.TransactionStatus;
import br.com.ian.cf.domain.enums.TransactionType;
import br.com.ian.cf.domain.model.Transaction;
import br.com.ian.cf.domain.valueobject.Money;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TransactionMapper {
    public TransactionEntity toEntity(Transaction t) {
        TransactionEntity entity = new TransactionEntity();
        entity.id = t.getId();
        copy(t, entity);
        return entity;
    }

    void copy(Transaction t, TransactionFields entity) {
        entity.revision = t.getVersion();
        entity.source = t.getSource().name();
        entity.amount = t.getAmount().amount();
        entity.currency = t.getAmount().currency().getCurrencyCode();
        entity.type = t.getType().name();
        entity.date = t.getDate();
        entity.status = t.getStatus().name();
        entity.description = t.getDescription();
        entity.originalTransactionId = t.getOriginalTransactionId();
    }

    public Transaction toTransaction(TransactionEntity e) {
        return toTransaction(e.id, e);
    }

    Transaction toTransaction(java.util.UUID id, TransactionFields e) {
        TransactionSource source = e.source == null
                ? (e.originalTransactionId == null ? TransactionSource.MANUAL : TransactionSource.SYSTEM)
                : TransactionSource.valueOf(e.source);
        return Transaction.restore(id, new Money(e.amount, Currency.getInstance(e.currency)),
                TransactionType.valueOf(e.type), e.description, e.date, TransactionStatus.valueOf(e.status),
                e.originalTransactionId, e.revision == null ? 1 : e.revision, source);
    }
}
