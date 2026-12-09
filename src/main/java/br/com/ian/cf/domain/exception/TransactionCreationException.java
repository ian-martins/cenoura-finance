package br.com.ian.cf.domain.exception;

public class TransactionCreationException extends TransactionException {

    public TransactionCreationException(Long id) {
        super("Transaction not found: " + id);
    }

}
