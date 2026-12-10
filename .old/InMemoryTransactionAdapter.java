package br.com.ian.cf.infrastructure.adapter.output.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.ian.cf.application.port.output.TransactionPersistencePort;
import br.com.ian.cf.domain.model.Transaction;

@Deprecated
public class InMemoryTransactionAdapter implements TransactionPersistencePort {

    @Override
    public Transaction create(Transaction transaction) {
        System.out.println("Transação salva: " + transaction.getId());
        return transaction;
    }

    @Override
    public Optional<Transaction> findById(UUID id) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'findById'");
    }

    @Override
    public List<Transaction> findAll() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'findAll'");
    }

    @Override
    public void delete(UUID id) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'delete'");
    }

    @Override
    public List<Transaction> createLot(List<Transaction> transaction) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'createLot'");
    }

}