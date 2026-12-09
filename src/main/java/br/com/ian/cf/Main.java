package br.com.ian.cf;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Currency;
import java.util.UUID;

import br.com.ian.cf.application.port.input.TransactionCommandUseCase;
import br.com.ian.cf.application.port.output.TransactionPersistencePort;
import br.com.ian.cf.application.service.TransactionService;
import br.com.ian.cf.domain.enums.TransactionStatus;
import br.com.ian.cf.domain.enums.TransactionType;
import br.com.ian.cf.domain.model.Transaction;
import br.com.ian.cf.domain.valueobject.Money;
import br.com.ian.cf.infrastructure.adapter.output.persistence.InMemoryTransactionAdapter;

public class Main {

    public static void main(String[] args) {

        Transaction transaction = new Transaction(
                null,
                new Money(BigDecimal.valueOf(150), Currency.getInstance("BRL")),
                TransactionType.EXPENSE,
                "Outros",
                LocalDate.now(ZoneId.of("America/Sao_Paulo")),
                TransactionStatus.PENDING);

        // TransactionPort adapter = new InMemoryTransactionAdapter();
        // TransactionCommandUseCase useCase = new TransactionPersistencePort(adapter);
        // useCase.execute(transaction);

        TransactionPersistencePort adapter = new InMemoryTransactionAdapter();
        TransactionCommandUseCase useCase = new TransactionService(adapter);

        useCase.create(transaction).print(1);

    }
}
/*
 * 
 * o TransactionCommandUseCase vai "delegar ao" TransactionService oq ele vai
 * poder fazer, ate aqui entendi
 * mas esta confuso como o TransactionPersistencePort e o TransactionService se
 * relacionam, agora que as classes não sao mais uma funcao apenas
 */