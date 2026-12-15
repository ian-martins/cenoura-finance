package br.com.ian.cf.infrastructure.adapter.output.persistence.postgres;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.ian.cf.application.port.output.TransactionPersistencePort;
import br.com.ian.cf.domain.model.Transaction;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.LockModeType;

@ApplicationScoped
public class PostgresTransactionAdapter implements TransactionPersistencePort {
    private final TransactionRepository repository;
    private final TransactionMapper mapper;

    public PostgresTransactionAdapter(TransactionRepository repository, TransactionMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Transaction create(Transaction transaction) {
        repository.persist(mapper.toEntity(transaction));
        return transaction;
    }

    @Override
    public List<Transaction> findAll() {
        return repository.listAll().stream().map(mapper::toTransaction).toList();
    }

    @Override
    public Optional<Transaction> findById(UUID id) {
        return repository.findByIdOptional(id).map(mapper::toTransaction);
    }

    @Override
    public Optional<Transaction> findForUpdate(UUID id) {
        return repository.findByIdOptional(id, LockModeType.PESSIMISTIC_WRITE).map(mapper::toTransaction);
    }

    @Override
    public BigDecimal refundedAmount(UUID id) {
        return repository.refundedAmount(id);
    }

    @Override
    public void updateStatus(Transaction transaction) {
        repository.findById(transaction.getId()).status = transaction.getStatus().name();
    }
}
