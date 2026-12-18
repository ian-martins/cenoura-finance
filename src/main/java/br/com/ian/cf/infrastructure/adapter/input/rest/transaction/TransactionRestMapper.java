package br.com.ian.cf.infrastructure.adapter.input.rest.transaction;

import java.util.Currency;

import br.com.ian.cf.domain.enums.TransactionStatus;
import br.com.ian.cf.domain.enums.TransactionType;
import br.com.ian.cf.domain.exception.TransactionException;
import br.com.ian.cf.domain.model.Transaction;
import br.com.ian.cf.domain.valueobject.Money;
import br.com.ian.cf.infrastructure.adapter.input.rest.transaction.dto.TransactionRequestDTO;
import br.com.ian.cf.infrastructure.adapter.input.rest.transaction.dto.TransactionResponseDTO;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TransactionRestMapper {
    public Transaction toDomain(TransactionRequestDTO dto) {
        if (dto == null || dto.amount() == null || dto.currency() == null
                || dto.status() == null || dto.type() == null) {
            throw new TransactionException("Valor, moeda, estado e tipo são obrigatórios");
        }
        if (dto.id() != null) {
            throw new TransactionException("O identificador é gerado pelo sistema");
        }
        try {
            Money money = new Money(dto.amount(), Currency.getInstance(dto.currency()));
            return Transaction.create(money, TransactionType.valueOf(dto.type()), dto.description(),
                    dto.date(), TransactionStatus.valueOf(dto.status()));
        } catch (IllegalArgumentException ex) {
            throw new TransactionException("Moeda, tipo ou estado inválido");
        }
    }

    public TransactionResponseDTO toResponse(Transaction t) {
        return new TransactionResponseDTO(t.getId(), t.getAmount().amount(), t.getAmount().currency().getCurrencyCode(),
                t.getType().name(), t.getDate(), t.getStatus().name(), t.getDescription(), t.getOriginalTransactionId(), t.getVersion(), t.getSource().name());
    }
}
