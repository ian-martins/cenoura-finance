package br.com.ian.cf.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import br.com.ian.cf.domain.enums.TransactionSource;

import br.com.ian.cf.domain.enums.TransactionStatus;
import br.com.ian.cf.domain.enums.TransactionType;
import br.com.ian.cf.domain.exception.TransactionConflictException;
import br.com.ian.cf.domain.exception.TransactionException;
import br.com.ian.cf.domain.valueobject.Money;

import static br.com.ian.cf.domain.enums.TransactionStatus.*;
import static br.com.ian.cf.domain.enums.TransactionType.*;

public final class Transaction {
    private final long version;
    private final TransactionSource source;
    private final UUID id;
    private final Money amount;
    private final TransactionType type;
    private final String description;
    private final LocalDate date;
    private final TransactionStatus status;
    private final UUID originalTransactionId;

    private Transaction(UUID id, Money amount, TransactionType type, String description,
            LocalDate date, TransactionStatus status, UUID originalTransactionId, long version, TransactionSource source) {
        this.source = java.util.Objects.requireNonNull(source);
        this.version = version;
        if (id == null || type == null || date == null || status == null) {
            throw new TransactionException("Identificador, tipo, data e estado são obrigatórios");
        }
        if (amount == null || !amount.isPositive()) {
            throw new TransactionException("O valor deve ser positivo");
        }
        if (description == null || description.isBlank()) {
            throw new TransactionException("A descrição é obrigatória");
        }
        boolean refund = type == REFUND_CREDIT || type == REFUND_DEBIT;
        if (refund != (originalTransactionId != null) || (refund && status != POSTED)) {
            throw new TransactionException("Vínculo de estorno inválido");
        }
        this.id = id;
        this.amount = amount;
        this.type = type;
        this.description = description.strip();
        this.date = date;
        this.status = status;
        this.originalTransactionId = originalTransactionId;
    }

    public static Transaction create(Money amount, TransactionType type, String description,
            LocalDate date, TransactionStatus status) {
        if (status != PENDING && status != POSTED) {
            throw new TransactionException("O estado inicial deve ser PENDING ou POSTED");
        }
        return new Transaction(UUID.randomUUID(), amount, type, description, date, status, null, 1, TransactionSource.MANUAL);
    }

    public static Transaction restore(UUID id, Money amount, TransactionType type, String description,
            LocalDate date, TransactionStatus status, UUID originalTransactionId) {
        return restore(id, amount, type, description, date, status, originalTransactionId, 1,
                originalTransactionId == null ? TransactionSource.MANUAL : TransactionSource.SYSTEM);
    }

    public static Transaction restore(UUID id, Money amount, TransactionType type, String description,
            LocalDate date, TransactionStatus status, UUID originalTransactionId, long version, TransactionSource source) {
        return new Transaction(id, amount, type, description, date, status, originalTransactionId, version, source);
    }

    public Transaction edit(long expectedVersion, Money newAmount, TransactionType newType,
            String newDescription, LocalDate newDate) {
        if (expectedVersion != version) {
            throw new TransactionConflictException("Versão desatualizada. Consulte o lançamento novamente");
        }
        if (source != TransactionSource.MANUAL || originalTransactionId != null || (status != PENDING && status != POSTED)) {
            throw new TransactionConflictException("A edição exige um lançamento manual pendente ou efetivado sem estornos");
        }
        Transaction edited = new Transaction(id, newAmount, newType, newDescription, newDate, status, null, version + 1, source);
        if (amount.currency().equals(newAmount.currency()) && amount.amount().compareTo(newAmount.amount()) == 0
                && type == newType && date.equals(newDate) && description.equals(edited.description)) {
            return this;
        }
        return edited;
    }

    public Transaction confirm() {
        return transitionFromPending(POSTED);
    }

    public Transaction cancel() {
        return transitionFromPending(CANCELLED);
    }

    private Transaction transitionFromPending(TransactionStatus next) {
        if (status != PENDING) {
            throw new TransactionConflictException("A transação precisa estar pendente");
        }
        return withStatus(next);
    }

    private Transaction withStatus(TransactionStatus next) {
        return new Transaction(id, amount, type, description, date, next, originalTransactionId, version + 1, source);
    }

    public record Refund(Transaction original, Transaction entry) {}

    public Refund refund(BigDecimal alreadyRefunded, BigDecimal requested, LocalDate refundDate) {
        if (originalTransactionId != null || (status != POSTED && status != PARTIALLY_REFUNDED)) {
            throw new TransactionConflictException("A transação não admite estorno");
        }
        if (refundDate == null || refundDate.isBefore(date)) {
            throw new TransactionException("A data do estorno deve ser igual ou posterior à da transação");
        }
        BigDecimal remaining = amount.amount().subtract(alreadyRefunded);
        if (requested == null || requested.signum() <= 0) {
            throw new TransactionException("O valor do estorno deve ser positivo");
        }
        if (requested.compareTo(remaining) > 0) {
            throw new TransactionConflictException("O estorno excede o valor restante");
        }
        TransactionStatus next = requested.compareTo(remaining) == 0 ? REFUNDED : PARTIALLY_REFUNDED;
        Transaction entry = new Transaction(UUID.randomUUID(), new Money(requested, amount.currency()),
                type == EXPENSE ? REFUND_CREDIT : REFUND_DEBIT, "Estorno", refundDate, POSTED, id, 1, TransactionSource.SYSTEM);
        return new Refund(withStatus(next), entry);
    }

    public TransactionSource getSource() { return source; }
    public long getVersion() { return version; }
    public UUID getId() { return id; }
    public Money getAmount() { return amount; }
    public TransactionType getType() { return type; }
    public String getDescription() { return description; }
    public LocalDate getDate() { return date; }
    public TransactionStatus getStatus() { return status; }
    public UUID getOriginalTransactionId() { return originalTransactionId; }
}
