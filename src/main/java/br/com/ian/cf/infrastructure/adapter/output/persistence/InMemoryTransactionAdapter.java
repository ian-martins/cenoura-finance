package br.com.ian.cf.infrastructure.adapter.output.persistence;

import br.com.ian.cf.application.port.output.TransactionPersistencePort;
import br.com.ian.cf.domain.model.Transaction;

public class InMemoryTransactionAdapter implements TransactionPersistencePort {

    @Override
    public Transaction create(Transaction transaction) {
        System.out.println("Transação salva: " + transaction.getId());
        return transaction;
    }
}