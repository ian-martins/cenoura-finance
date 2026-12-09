package br.com.ian.cf.infrastructure.adapter.input.rest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Currency;

import org.jboss.resteasy.reactive.RestResponse;

import br.com.ian.cf.application.port.input.TransactionCommandUseCase;
import br.com.ian.cf.application.port.output.TransactionPersistencePort;
import br.com.ian.cf.application.service.TransactionService;
import br.com.ian.cf.domain.enums.TransactionStatus;
import br.com.ian.cf.domain.enums.TransactionType;
import br.com.ian.cf.domain.model.Transaction;
import br.com.ian.cf.domain.valueobject.Money;
import br.com.ian.cf.infrastructure.adapter.output.persistence.InMemoryTransactionAdapter;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.UriInfo;

@Path("/transactions")
// @Produces(MediaType)
// @Consumes(MediaType.APPLICATION_JSON)
public class TransactionController {

    
    private final TransactionCommandUseCase transactionCommandUseCase;

    public TransactionController(
            TransactionCommandUseCase transactionCommandUseCase) {
        this.transactionCommandUseCase = transactionCommandUseCase;
    }

    @GET
    public RestResponse<Void> create() {
        Transaction transaction = new Transaction(
                null,
                new Money(BigDecimal.valueOf(150), Currency.getInstance("BRL")),
                TransactionType.EXPENSE,
                "Outros",
                LocalDate.now(ZoneId.of("America/Sao_Paulo")),
                TransactionStatus.PENDING);
            
        transactionCommandUseCase.create(transaction);
        
        return RestResponse.ok();
    }

}
