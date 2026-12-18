package br.com.ian.cf.application.port.input;

import br.com.ian.cf.domain.enums.TransactionType;
import br.com.ian.cf.domain.valueobject.Money;
import java.util.UUID;
import java.util.List;
import br.com.ian.cf.domain.model.Transaction;
import java.math.BigDecimal;
import java.time.LocalDate;

public interface TransactionCommandUseCase {
    Transaction create(Transaction transaction);
    List<Transaction> createInLots(List<Transaction> transactions);
    Transaction edit(UUID id, long expectedVersion, Money amount, TransactionType type, String description, LocalDate date);
    Transaction confirm(UUID id);
    Transaction cancel(UUID id);
    Transaction refund(UUID id, BigDecimal amount, LocalDate date);
    Transaction refundRemaining(UUID id);
}
