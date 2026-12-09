package br.com.ian.cf.infrastructure.adapter.input.rest.transaction;

import java.net.URI;

import org.jboss.resteasy.reactive.RestResponse;

import br.com.ian.cf.application.port.input.TransactionCommandUseCase;
import br.com.ian.cf.domain.model.Transaction;
import br.com.ian.cf.infrastructure.adapter.input.rest.transaction.dto.TransactionRequestDTO;
import br.com.ian.cf.infrastructure.adapter.input.rest.transaction.dto.TransactionResponseDTO;
import br.com.ian.cf.infrastructure.adapter.output.persistence.postgres.TransactionEntity;
import br.com.ian.cf.infrastructure.adapter.output.persistence.postgres.TransactionMapper;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

@Path("/transactions")
// @Produces(MediaType)
// @Consumes(MediaType.APPLICATION_JSON)
public class TransactionController {

    @Inject
    TransactionMapper mapper;

    @Inject
    TransactionRestMapper restMapper;

    private final TransactionCommandUseCase transactionCommandUseCase;

    public TransactionController(
            TransactionCommandUseCase transactionCommandUseCase) {
        this.transactionCommandUseCase = transactionCommandUseCase;
    }

    @GET
    public RestResponse<TransactionEntity> create() {
        return RestResponse.ok();
    }

    @POST
    @Transactional
    public RestResponse<TransactionResponseDTO> create(TransactionRequestDTO request, @Context UriInfo uriInfo) {
        // @Context UriInfo uriInfo
        Transaction transaction = restMapper.toDomain(request);
        Transaction created = transactionCommandUseCase.create(transaction);

        @SuppressWarnings("unused")
        URI location = uriInfo
                .getAbsolutePathBuilder()
                .path(transaction.getId().toString())
                .build();
        
        return RestResponse.status(Response.Status.CREATED, restMapper.toResponse(created));
    }

}
