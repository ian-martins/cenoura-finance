package br.com.ian.cf.domain.exception;

import java.util.UUID;

public class TransactionNotFoundException extends TransactionException {
    public TransactionNotFoundException(UUID id) {
        super("Transação não encontrada: " + id);
    }
}
