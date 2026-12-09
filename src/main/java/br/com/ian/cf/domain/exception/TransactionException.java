package br.com.ian.cf.domain.exception;

public class TransactionException extends RuntimeException {

    public TransactionException(String message) {
        super("Transaction Error: " + message);
    }

    public TransactionException(String message, Throwable cause) {
        super(message, cause);
    }
}
