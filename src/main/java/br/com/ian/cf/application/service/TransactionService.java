package br.com.ian.cf.application.service;

import br.com.ian.cf.domain.enums.TransactionType;
import br.com.ian.cf.domain.valueobject.Money;
import java.util.UUID;
import java.util.List;
import br.com.ian.cf.domain.model.Transaction;
import br.com.ian.cf.domain.model.TransactionRevision;
import java.math.BigDecimal;
import java.time.LocalDate;

import br.com.ian.cf.application.port.input.TransactionCommandUseCase;
import br.com.ian.cf.application.port.input.TransactionQueryUseCase;
import br.com.ian.cf.application.port.output.TransactionPersistencePort;
import br.com.ian.cf.domain.exception.TransactionException;
import br.com.ian.cf.domain.exception.TransactionNotFoundException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class TransactionService implements TransactionCommandUseCase, TransactionQueryUseCase {
    private final TransactionPersistencePort repository;

    public TransactionService(TransactionPersistencePort repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public Transaction create(Transaction transaction) {
        return repository.create(transaction);
    }

    @Override
    @Transactional
    public List<Transaction> createInLots(List<Transaction> transactions) {
        if (transactions == null || transactions.isEmpty()) {
            throw new TransactionException("O lote deve conter pelo menos uma transação");
        }
        return transactions.stream().map(repository::create).toList();
    }

    @Override
    public List<Transaction> findAll() {
        return repository.findAll();
    }

    @Override
    public Transaction findById(UUID id) {
        return repository.findById(id).orElseThrow(() -> new TransactionNotFoundException(id));
    }

    @Override
    @Transactional
    public Transaction edit(UUID id, long expectedVersion, Money amount, TransactionType type, String description, LocalDate date) {
        Transaction current = lock(id);
        Transaction edited = current.edit(expectedVersion, amount, type, description, date);
        if (edited.getVersion() != current.getVersion()) {
            repository.update(edited);
        }
        return edited;
    }

    @Override
    public List<TransactionRevision> history(UUID id) {
        Transaction current = findById(id);
        List<TransactionRevision> revisions = repository.history(id);
        return revisions.isEmpty() ? List.of(new TransactionRevision(current, null)) : revisions;
    }

    private Transaction lock(UUID id) {
        return repository.findForUpdate(id).orElseThrow(() -> new TransactionNotFoundException(id));
    }

    @Override
    @Transactional
    public Transaction confirm(UUID id) {
        Transaction confirmed = lock(id).confirm();
        repository.update(confirmed);
        return confirmed;
    }

    @Override
    @Transactional
    public Transaction cancel(UUID id) {
        Transaction cancelled = lock(id).cancel();
        repository.update(cancelled);
        return cancelled;
    }

    @Override
    @Transactional
    public Transaction refund(UUID id, BigDecimal amount, LocalDate date) {
        Transaction original = lock(id);
        return saveRefund(original.refund(repository.refundedAmount(id), amount, date)).entry();
    }

    @Override
    @Transactional
    public Transaction refundRemaining(UUID id) {
        Transaction original = lock(id);
        BigDecimal refunded = repository.refundedAmount(id);
        BigDecimal remaining = original.getAmount().amount().subtract(refunded);
        return saveRefund(original.refund(refunded, remaining, LocalDate.now())).original();
    }

    private Transaction.Refund saveRefund(Transaction.Refund refund) {
        repository.update(refund.original());
        repository.create(refund.entry());
        return refund;
    }
}
