package br.com.ian.cf.infrastructure.adapter.input.rest.transaction;

import java.util.Currency;

import br.com.ian.cf.domain.enums.TransactionStatus;
import br.com.ian.cf.domain.enums.TransactionType;
import br.com.ian.cf.domain.model.Transaction;
import br.com.ian.cf.domain.valueobject.Money;
import br.com.ian.cf.infrastructure.adapter.input.rest.transaction.dto.TransactionRequestDTO;
import br.com.ian.cf.infrastructure.adapter.input.rest.transaction.dto.TransactionResponseDTO;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TransactionRestMapper {

    public Transaction toDomain(TransactionRequestDTO dto) {

        Money money = new Money(
                dto.amount(),
                Currency.getInstance(dto.currency()));

        return new Transaction(dto.id(), money, TransactionType.valueOf(dto.type()), dto.description(), dto.date(),
                TransactionStatus.valueOf(dto.status()));
    }

    public TransactionResponseDTO toResponse(Transaction transaction) {

        return new TransactionResponseDTO(
                transaction.getId(),
                transaction.getAmount().amount(),
                transaction.getAmount().currency().toString(),
                transaction.getType().name(),
                transaction.getDate(),
                transaction.getType().name(),
                transaction.getDescription());

    }
}
