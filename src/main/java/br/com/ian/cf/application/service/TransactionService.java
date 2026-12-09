package br.com.ian.cf.application.service;

import java.util.UUID;

import br.com.ian.cf.application.port.input.TransactionCommandUseCase;
import br.com.ian.cf.application.port.output.TransactionPersistencePort;
import br.com.ian.cf.domain.model.Transaction;

public class TransactionService implements TransactionCommandUseCase {

    private final TransactionPersistencePort adapter;

    public TransactionService(TransactionPersistencePort adapter) {
        this.adapter = adapter;
    }

    @Override
    public Transaction create(Transaction transaction) {
        adapter.save(transaction);
        return transaction;
    }

    @Override
    public Transaction Update(Transaction transaction) {
        System.out.println("Update");
        throw new UnsupportedOperationException("Unimplemented method 'Update'");
    }

    @Override
    public Transaction Delete(UUID id) {
        System.out.println("Delete");
        throw new UnsupportedOperationException("Unimplemented method 'Delete'");
    }

}
