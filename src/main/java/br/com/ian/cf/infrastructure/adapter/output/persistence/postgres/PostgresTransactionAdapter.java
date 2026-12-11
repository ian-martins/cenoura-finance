package br.com.ian.cf.infrastructure.adapter.output.persistence.postgres;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.ian.cf.application.port.output.TransactionPersistencePort;
import br.com.ian.cf.domain.enums.TransactionStatus;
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
    public Transaction create(Transaction transaction) {
        transactionRepository.persist(mapper.toEntity(transaction));
        return findById(transaction.getId()).get();
    }

    @Override
    public List<Transaction> createInLots(List<Transaction> transactions) {
        throw new UnsupportedOperationException("Unimplemented method 'createInLots'");

    }

    @Override
    public List<Transaction> findAll() {
        return mapper.toTransactionList(transactionRepository.findAll().list());
    }

    @Override
    public Optional<Transaction> findById(UUID id) {
        return Optional.of(mapper.toTransaction(transactionRepository.findById(id)));
    }

    @Override
    public Transaction updateTransaction(Transaction transaction, TransactionStatus status) {
        TransactionEntity entity = mapper.toEntity(transaction);
        // RETOMAR_AQUI_II3
        transactionRepository.updateStatus(entity.getId(), status.name());

        return transaction;
    }

    @Override
    public void delete(UUID id) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'delete'");
    }

}
