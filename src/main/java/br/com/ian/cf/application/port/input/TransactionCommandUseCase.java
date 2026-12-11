package br.com.ian.cf.application.port.input;

import java.util.List;
import java.util.UUID;

import br.com.ian.cf.domain.model.Transaction;

public interface TransactionCommandUseCase {
    
    Transaction create(Transaction transaction);

    List<Transaction> createInLots(List<Transaction> transaction);

    Transaction updateStatusToPosted(UUID id);

    Transaction updateStatusToCancelled(UUID id);
    
    Transaction updateStatusToRefunded(UUID id);

    void updateDescription(String description);


}
