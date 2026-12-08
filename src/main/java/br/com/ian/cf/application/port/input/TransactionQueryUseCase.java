package br.com.ian.cf.application.port.input;

import br.com.ian.cf.domain.model.Transaction;

public interface TransactionQueryUseCase {
    Transaction findAll();
}
