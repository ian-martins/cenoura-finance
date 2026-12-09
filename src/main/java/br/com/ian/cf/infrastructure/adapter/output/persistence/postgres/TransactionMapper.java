package br.com.ian.cf.infrastructure.adapter.output.persistence.postgres;

import java.util.Currency;

import br.com.ian.cf.domain.enums.TransactionStatus;
import br.com.ian.cf.domain.enums.TransactionType;
import br.com.ian.cf.domain.model.Transaction;
import br.com.ian.cf.domain.valueobject.Money;
import br.com.ian.cf.infrastructure.adapter.output.persistence.postgres.TransactionEntity;

public class TransactionMapper {

    public TransactionEntity toEntity(Transaction t) {
        return new TransactionEntity(
                t.getId(),
                t.getAmount().amount(),
                t.getAmount().currency().getCurrencyCode(),
                t.getType().toString(),
                t.getDate(),
                t.getStatus().toString(),
                t.getDescription());
    };

    public Transaction toTransaction(TransactionEntity e) {

        return new Transaction(
                e.getId(),
                new Money(e.getAmount(), Currency.getInstance(e.getCurrency())),
                TransactionType.valueOf(e.getType()),
                e.getDescription(),
                e.getDate(),
                TransactionStatus.valueOf(e.getStatus()));

    }
}
