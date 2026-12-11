package br.com.ian.cf.application.service;

import java.util.ArrayList;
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
        transaction.setId();
        adapter.create(transaction);
        return transaction;
    }

    @Transactional
    @Override
    public List<Transaction> createInLots(List<Transaction> transactions) {
        List<Transaction> response = new ArrayList<>(transactions.size());
        for (Transaction transaction : transactions) {
            response.add(create(transaction));
        }
        return response;
    }

    @Override
    public List<Transaction> findAll() {
        return adapter.findAll();
    }

    @Override
    public Optional<Transaction> findById(UUID id) {
        return adapter.findById(id);
    }

    @Override
    @Transactional
    public Transaction updateStatusToPosted(UUID id) {
        Transaction transaction = findById(id).get();
        transaction.confirm();
        transaction = adapter.updateTransaction(transaction, TransactionStatus.POSTED);
        return transaction;
    }

    @Override
    @Transactional
    public Transaction updateStatusToCancelled(UUID id) {
        Transaction transaction = findById(id).get();
        transaction.cancel();
        transaction = adapter.updateTransaction(transaction, TransactionStatus.CANCELLED);
        return transaction;
    }

    @Override
    @Transactional
    public Transaction updateStatusToRefunded(UUID id) {
        Transaction transaction = findById(id).get();
        transaction.refund();
        transaction = adapter.updateTransaction(transaction, TransactionStatus.REFUNDED);
        return transaction;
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

}
