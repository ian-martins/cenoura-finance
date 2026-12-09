package br.com.ian.cf.domain.exception;

public class TransactionNotFoundException extends TransactionException{

    public TransactionNotFoundException(Long id) {
        super("Transaction not found: " + id);
    }
}
