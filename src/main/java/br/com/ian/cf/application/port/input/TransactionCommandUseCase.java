package br.com.ian.cf.application.port.input;

import br.com.ian.cf.domain.enums.TransactionStatus;
import br.com.ian.cf.domain.model.Transaction;

public interface TransactionCommandUseCase {
    
    Transaction create(Transaction transaction);

    void updateDescription(String description);
    
    void updateStatus(TransactionStatus status);

}
