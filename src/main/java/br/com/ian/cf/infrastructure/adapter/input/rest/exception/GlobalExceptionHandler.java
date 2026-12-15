package br.com.ian.cf.infrastructure.adapter.input.rest.exception;

import br.com.ian.cf.domain.exception.TransactionConflictException;
import br.com.ian.cf.domain.exception.TransactionException;
import br.com.ian.cf.domain.exception.TransactionNotFoundException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class GlobalExceptionHandler implements ExceptionMapper<TransactionException> {
    @Override
    public Response toResponse(TransactionException exception) {
        int status = switch (exception) {
            case TransactionNotFoundException ignored -> 404;
            case TransactionConflictException ignored -> 409;
            default -> 400;
        };
        return Response.status(status).entity(new ErrorResponse(status, exception.getMessage())).build();
    }
}
