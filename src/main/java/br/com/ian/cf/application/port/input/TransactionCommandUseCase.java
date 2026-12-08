package br.com.ian.cf.application.port.input;

import java.util.UUID;

import br.com.ian.cf.domain.model.Transaction;

public interface TransactionCommandUseCase {
    
    Transaction create(Transaction transaction);

    Transaction Update(Transaction transaction);

    Transaction Delete(UUID id);
}
