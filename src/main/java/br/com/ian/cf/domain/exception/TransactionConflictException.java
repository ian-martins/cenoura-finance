package br.com.ian.cf.domain.exception;

public class TransactionConflictException extends TransactionException {
    public TransactionConflictException(String message) {
        super(message);
    }
}
