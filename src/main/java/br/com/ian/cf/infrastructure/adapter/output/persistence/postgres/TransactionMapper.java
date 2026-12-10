package br.com.ian.cf.infrastructure.adapter.output.persistence.postgres;

import java.util.Currency;
import java.util.List;

import br.com.ian.cf.domain.enums.TransactionStatus;
import br.com.ian.cf.domain.enums.TransactionType;
import br.com.ian.cf.domain.model.Transaction;
import br.com.ian.cf.domain.valueobject.Money;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TransactionMapper {

    public TransactionEntity toEntity(Transaction t) {
        return new TransactionEntity(
                t.getId(),
                t.getAmount().amount(),
                t.getAmount().currency().getCurrencyCode(),
                t.getType().name(),
                t.getDate(),
                t.getStatus().name(),
                t.getDescription());
    };

    public List<TransactionEntity> toEntityList(List<Transaction> transactions) {
        return transactions.stream().map(this::toEntity).toList();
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

    public List<Transaction> toTransactionList(List<TransactionEntity> transactionEntitys){
        return transactionEntitys.stream().map(this::toTransaction).toList();
    }

}
