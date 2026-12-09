package br.com.ian.cf.application.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.ian.cf.application.port.input.TransactionCommandUseCase;
import br.com.ian.cf.application.port.input.TransactionQueryUseCase;
import br.com.ian.cf.application.port.output.TransactionPersistencePort;
import br.com.ian.cf.domain.enums.TransactionStatus;
import br.com.ian.cf.domain.exception.TransactionException;
import br.com.ian.cf.domain.model.Transaction;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class TransactionService implements TransactionCommandUseCase, TransactionQueryUseCase {

    @Inject
    private final TransactionPersistencePort adapter;

    public TransactionService(TransactionPersistencePort adapter) {
        this.adapter = adapter;
    }

    @Transactional
    @Override
    public Transaction create(Transaction transaction) {
        if (transaction.getAmount().amount().signum() <= 0) {
            throw new TransactionException("Transaction amount must be positive");
        }

        adapter.save(transaction);
        return transaction;
    }

    @Override
    public Optional<Transaction> findById(UUID id) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'findById'");
    }

    @Override
    public List<Transaction> findByBanking(UUID id) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'findByBanking'");
    }

    @Override
    public void updateDescription(String description) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'updateDescription'");
    }

    @Override
    public void updateStatus(TransactionStatus status) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'updateStatus'");
    }

    @Override
    public List<Transaction> findAll() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'findAll'");
    }

}
