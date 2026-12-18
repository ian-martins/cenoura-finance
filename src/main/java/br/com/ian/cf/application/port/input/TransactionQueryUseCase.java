package br.com.ian.cf.application.port.input;

import br.com.ian.cf.domain.model.TransactionRevision;
import java.util.UUID;
import java.util.List;
import br.com.ian.cf.domain.model.Transaction;

public interface TransactionQueryUseCase {
    List<TransactionRevision> history(UUID id);
    List<Transaction> findAll();
    Transaction findById(UUID id);
}
