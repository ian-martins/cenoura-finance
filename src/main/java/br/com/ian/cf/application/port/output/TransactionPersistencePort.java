package br.com.ian.cf.application.port.output;

import br.com.ian.cf.domain.model.Transaction;

public interface TransactionPersistencePort {

    Transaction create(Transaction transaction);

}
