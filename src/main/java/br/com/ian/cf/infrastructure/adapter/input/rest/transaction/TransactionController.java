package br.com.ian.cf.infrastructure.adapter.input.rest.transaction;

import java.util.List;
import java.util.UUID;

import org.jboss.resteasy.reactive.RestResponse;

import br.com.ian.cf.application.port.input.TransactionCommandUseCase;
import br.com.ian.cf.application.port.input.TransactionQueryUseCase;
import br.com.ian.cf.domain.exception.TransactionException;
import br.com.ian.cf.domain.model.Transaction;
import br.com.ian.cf.infrastructure.adapter.input.rest.transaction.dto.RefundRequestDTO;
import br.com.ian.cf.infrastructure.adapter.input.rest.transaction.dto.TransactionRequestDTO;
import br.com.ian.cf.infrastructure.adapter.input.rest.transaction.dto.TransactionResponseDTO;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response.Status;

@Path("/transactions")
public class TransactionController {
    private final TransactionCommandUseCase commands;
    private final TransactionQueryUseCase queries;
    private final TransactionRestMapper mapper;

    public TransactionController(TransactionCommandUseCase commands, TransactionQueryUseCase queries,
            TransactionRestMapper mapper) {
        this.commands = commands;
        this.queries = queries;
        this.mapper = mapper;
    }

    @POST
    @Path("/new")
    public RestResponse<TransactionResponseDTO> create(TransactionRequestDTO request) {
        return RestResponse.status(Status.CREATED, mapper.toResponse(commands.create(mapper.toDomain(request))));
    }

    @POST
    @Path("/news")
    public RestResponse<List<TransactionResponseDTO>> createBatch(List<TransactionRequestDTO> request) {
        if (request == null) {
            throw new TransactionException("Informe uma lista de transações");
        }
        List<Transaction> created = commands.createInLots(request.stream().map(mapper::toDomain).toList());
        return RestResponse.status(Status.CREATED, created.stream().map(mapper::toResponse).toList());
    }

    @GET
    @Path("/all")
    public List<TransactionResponseDTO> findAll() {
        return queries.findAll().stream().map(mapper::toResponse).toList();
    }

    @GET
    @Path("/{id}")
    public TransactionResponseDTO findById(@PathParam("id") UUID id) {
        return mapper.toResponse(queries.findById(id));
    }

    @PATCH
    @Path("/{id}/posted")
    public TransactionResponseDTO confirm(@PathParam("id") UUID id) {
        return mapper.toResponse(commands.confirm(id));
    }

    @PATCH
    @Path("/{id}/cancelled")
    public TransactionResponseDTO cancel(@PathParam("id") UUID id) {
        return mapper.toResponse(commands.cancel(id));
    }

    @PATCH
    @Path("/{id}/refunded")
    public TransactionResponseDTO refundRemaining(@PathParam("id") UUID id) {
        return mapper.toResponse(commands.refundRemaining(id));
    }

    @POST
    @Path("/{id}/refunds")
    public RestResponse<TransactionResponseDTO> refund(@PathParam("id") UUID id, RefundRequestDTO request) {
        if (request == null) {
            throw new TransactionException("Informe o valor e a data do estorno");
        }
        return RestResponse.status(Status.CREATED,
                mapper.toResponse(commands.refund(id, request.amount(), request.date())));
    }
}
