package br.com.ian.cf.application.port.output;

import br.com.ian.cf.domain.model.TransactionRevision;
import java.util.UUID;
import java.util.List;
import br.com.ian.cf.domain.model.Transaction;
import java.util.Optional;
import java.math.BigDecimal;

public interface TransactionPersistencePort {
    Transaction create(Transaction transaction);
    List<TransactionRevision> history(UUID id);
    List<Transaction> findAll();
    Optional<Transaction> findById(UUID id);
    Optional<Transaction> findForUpdate(UUID id);
    BigDecimal refundedAmount(UUID id);
    void update(Transaction transaction);
}
