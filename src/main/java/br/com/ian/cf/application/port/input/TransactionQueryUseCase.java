package br.com.ian.cf.application.port.input;

import java.util.UUID;
import java.util.List;
import br.com.ian.cf.domain.model.Transaction;

public interface TransactionQueryUseCase {
    List<Transaction> findAll();
    Transaction findById(UUID id);
}
