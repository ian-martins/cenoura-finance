package br.com.ian.cf.application.port.output;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.ian.cf.domain.enums.TransactionStatus;
import br.com.ian.cf.domain.model.Transaction;

public interface TransactionPersistencePort {

    Transaction create(Transaction transaction);
   
    List<Transaction> findAll();
    
    List<Transaction> createInLots(List<Transaction> transaction);
    
    Optional<Transaction> findById(UUID id);

    Transaction updateTransaction(Transaction transaction, TransactionStatus status);

    //void updateStatusToPosted(Transaction transaction);

    void delete(UUID id);
}
