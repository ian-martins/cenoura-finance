package br.com.ian.cf.application.port.input;

import java.util.List;
import java.util.UUID;

import br.com.ian.cf.domain.enums.TransactionStatus;
import br.com.ian.cf.domain.model.Transaction;

public interface TransactionCommandUseCase {
    
    Transaction create(Transaction transaction);

    List<Transaction> createInLots(List<Transaction> transaction);

    void updateStatus(UUID id, TransactionStatus status);

    void updateDescription(String description);


}
