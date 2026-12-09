package br.com.ian.cf.application.port.input;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.ian.cf.domain.model.Transaction;

public interface TransactionQueryUseCase {
    
    List<Transaction> findAll();

    Optional<Transaction> findById(UUID id);

    List<Transaction> findByBanking(UUID id);
    
}
