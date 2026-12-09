package br.com.ian.cf.application.port.output;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.ian.cf.domain.model.Transaction;

public interface TransactionPersistencePort {

    Transaction save(Transaction transaction);
    
    Optional<Transaction> findById(UUID id);

    List<Transaction> findAll();

    void delete(UUID id);
}
