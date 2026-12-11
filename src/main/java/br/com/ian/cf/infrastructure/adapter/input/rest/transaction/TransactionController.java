package br.com.ian.cf.infrastructure.adapter.input.rest.transaction;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.jboss.resteasy.reactive.RestResponse;

import br.com.ian.cf.application.port.input.TransactionCommandUseCase;
import br.com.ian.cf.application.port.input.TransactionQueryUseCase;
import br.com.ian.cf.domain.enums.TransactionStatus;
import br.com.ian.cf.domain.model.Transaction;
import br.com.ian.cf.infrastructure.adapter.input.rest.transaction.dto.TransactionRequestDTO;
import br.com.ian.cf.infrastructure.adapter.input.rest.transaction.dto.TransactionResponseDTO;
import br.com.ian.cf.infrastructure.adapter.input.rest.transaction.dto.TransactionStatusRequestDTO;
import br.com.ian.cf.infrastructure.adapter.output.persistence.postgres.TransactionEntity;
import br.com.ian.cf.infrastructure.adapter.output.persistence.postgres.TransactionMapper;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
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
    private final TransactionQueryUseCase transactionQueryUseCase;

    public TransactionController(
            TransactionCommandUseCase transactionCommandUseCase, TransactionQueryUseCase transactionQueryUseCase) {
        this.transactionCommandUseCase = transactionCommandUseCase;
        this.transactionQueryUseCase = transactionQueryUseCase;
    }

    @POST
    @Transactional
    @Path("/new")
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

    @GET
    @Path("/all")
    public RestResponse<List<TransactionEntity>> findAll() {
        List<TransactionEntity> response = mapper.toEntityList(transactionQueryUseCase.findAll());
        return RestResponse.ok(response);
    }

    @POST
    @Transactional
    @Path("/news")
    public RestResponse<List<TransactionResponseDTO>> createLote(List<TransactionRequestDTO> request, @Context UriInfo uriInfo) {
        // @Context UriInfo uriInfo
        List<Transaction> transaction = restMapper.toDomainList(request);
        List<Transaction> created = transactionCommandUseCase.createInLots(transaction);

        return RestResponse.status(Response.Status.CREATED, restMapper.toResponseDTOList(created));
    }

    @GET
    @Path("/{id}")
    public RestResponse<TransactionResponseDTO> findByID(@PathParam("id") UUID id){
        System.out.println("aqui");

        return RestResponse.ok(restMapper.toResponse(transactionQueryUseCase.findById(id).get()));
    }

    @PATCH
    @Transactional
    @Path("/{id}/posted")
    public RestResponse<TransactionResponseDTO> updateStatusToPosted(@PathParam("id") UUID id){
        return RestResponse.ok(restMapper.toResponse(transactionCommandUseCase.updateStatusToPosted(id)));
    }

    @PATCH
    @Transactional
    @Path("/{id}/cancelled")
    public RestResponse<TransactionResponseDTO> updateStatusToCancelled(@PathParam("id") UUID id){
        return RestResponse.ok(restMapper.toResponse(transactionCommandUseCase.updateStatusToCancelled(id)));
    }

    @PATCH
    @Transactional
    @Path("/{id}/refunded")
    public RestResponse<TransactionResponseDTO> updateStatusToRefunded(@PathParam("id") UUID id){
        return RestResponse.ok(restMapper.toResponse(transactionCommandUseCase.updateStatusToRefunded(id)));
    }
}
