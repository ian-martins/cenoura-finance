package br.com.ian.cf.infrastructure.adapter.input.rest.exception;

import br.com.ian.cf.domain.exception.TransactionException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class GlobalExceptionHandler
        implements ExceptionMapper<TransactionException> {

    @Override
    public Response toResponse(TransactionException exception) {
        ErrorResponse error = new ErrorResponse(400, exception.getMessage());
        return Response.status(400).entity(error).build();
    }
}
