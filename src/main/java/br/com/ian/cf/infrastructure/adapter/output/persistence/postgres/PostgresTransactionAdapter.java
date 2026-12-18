package br.com.ian.cf.infrastructure.adapter.output.persistence.postgres;

import java.time.Instant;
import br.com.ian.cf.domain.model.TransactionRevision;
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
        recordRevision(transaction, Instant.now());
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
    public void update(Transaction transaction) {
        TransactionEntity current = repository.findById(transaction.getId());
        if (current.revision == null) {
            recordRevision(mapper.toTransaction(current), null);
        }
        mapper.copy(transaction, current);
        recordRevision(transaction, Instant.now());
    }

    private void recordRevision(Transaction transaction, Instant recordedAt) {
        TransactionRevisionEntity revision = new TransactionRevisionEntity();
        revision.id = UUID.randomUUID();
        revision.transactionId = transaction.getId();
        revision.recordedAt = recordedAt;
        mapper.copy(transaction, revision);
        repository.getEntityManager().persist(revision);
    }

    @Override
    public List<TransactionRevision> history(UUID id) {
        return repository.getEntityManager().createQuery(
                "from TransactionRevisionEntity r where r.transactionId = :id order by r.revision",
                TransactionRevisionEntity.class).setParameter("id", id).getResultList().stream()
                .map(r -> new TransactionRevision(mapper.toTransaction(r.transactionId, r), r.recordedAt)).toList();
    }
}
