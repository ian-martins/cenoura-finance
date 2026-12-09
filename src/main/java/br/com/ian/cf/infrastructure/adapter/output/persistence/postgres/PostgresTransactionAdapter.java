package br.com.ian.cf.infrastructure.adapter.output.persistence.postgres;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.ian.cf.application.port.output.TransactionPersistencePort;
import br.com.ian.cf.domain.model.Transaction;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class PostgresTransactionAdapter implements TransactionPersistencePort {

    @Inject
    TransactionRepository transactionRepository;

    @Inject
    TransactionMapper mapper;

    @Override
    public Transaction save(Transaction transaction) {
        transactionRepository.persist(mapper.toEntity(transaction));
        return findById(transaction.getId()).get();
    }

    @Override
    public Optional<Transaction> findById(UUID id) {
        return Optional.of(mapper.toTransaction(transactionRepository.findById(id)));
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

}
