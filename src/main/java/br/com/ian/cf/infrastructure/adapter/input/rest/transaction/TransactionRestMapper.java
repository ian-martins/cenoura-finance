package br.com.ian.cf.infrastructure.adapter.input.rest.transaction;

import java.util.Currency;
import java.util.List;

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
                transaction.getStatus().name(),
                transaction.getDescription());

    }

    public List<Transaction> toDomainList(List<TransactionRequestDTO> dtoList) {
        return dtoList.stream().map(this::toDomain).toList();
    }

    public List<TransactionResponseDTO> toResponseDTOList(List<Transaction> transactions){
        return transactions.stream().map(this::toResponse).toList();
    }
}
