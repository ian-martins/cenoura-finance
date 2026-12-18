package br.com.ian.cf.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;

import org.junit.jupiter.api.Test;

import br.com.ian.cf.domain.exception.TransactionConflictException;
import br.com.ian.cf.domain.exception.TransactionException;
import br.com.ian.cf.domain.valueobject.Money;

import static br.com.ian.cf.domain.enums.TransactionStatus.*;
import static br.com.ian.cf.domain.enums.TransactionType.*;
import static java.math.BigDecimal.*;
import static org.junit.jupiter.api.Assertions.*;

class TransactionTest {
    private final LocalDate date = LocalDate.of(2026, 1, 28);
    private final Money money = new Money(TEN, Currency.getInstance("USD"));
    private final Transaction pending = Transaction.create(money, EXPENSE, " Loja ", date, PENDING);

    @Test
    void transitionsPreserveIdentityAndOriginalValues() {
        Transaction posted = pending.confirm();
        assertEquals(PENDING, pending.getStatus());
        assertEquals(POSTED, posted.getStatus());
        assertEquals(pending.getId(), posted.getId());
        assertEquals("Loja", posted.getDescription());
        assertThrows(TransactionConflictException.class, posted::confirm);
        assertThrows(TransactionConflictException.class, posted::cancel);
        Transaction cancelled = pending.cancel();
        assertEquals(CANCELLED, cancelled.getStatus());
        assertThrows(TransactionConflictException.class, cancelled::confirm);
        assertThrows(TransactionConflictException.class, cancelled::cancel);
        assertThrows(TransactionConflictException.class, () -> cancelled.refund(ZERO, ONE, date));
        assertThrows(TransactionConflictException.class, () -> pending.refund(ZERO, ONE, date));
    }

    @Test
    void rejectsInvalidCreation() {
        assertThrows(TransactionException.class, () -> Transaction.create(money, EXPENSE, " ", date, POSTED));
        assertThrows(TransactionException.class, () -> Transaction.create(money, EXPENSE, "x", date, REFUNDED));
        assertThrows(TransactionException.class, () -> Transaction.create(money, REFUND_CREDIT, "x", date, POSTED));
        assertThrows(TransactionException.class, () ->
                Transaction.create(money.negate(), INCOME, "x", date, PENDING));
    }

    @Test
    void refundsAcrossMonthsPreservePurchaseAndCurrency() {
        var partial = pending.confirm().refund(ZERO, ONE, date.plusDays(6));
        assertEquals(PARTIALLY_REFUNDED, partial.original().getStatus());
        assertEquals(date, partial.original().getDate());
        assertEquals(money, partial.original().getAmount());
        assertEquals(date.plusDays(6), partial.entry().getDate());
        assertEquals(pending.getId(), partial.entry().getOriginalTransactionId());
        assertNotEquals(pending.getId(), partial.entry().getId());
        assertEquals(REFUND_CREDIT, partial.entry().getType());
        assertEquals(new Money(ONE, money.currency()), partial.entry().getAmount());
        assertThrows(TransactionConflictException.class, () -> partial.entry().refund(ZERO, ONE, date.plusDays(7)));
        assertThrows(TransactionConflictException.class, () -> partial.original().refund(ONE, TEN, date));
        var full = partial.original().refund(ONE, new BigDecimal("9.00"), date.plusDays(7));
        assertEquals(REFUNDED, full.original().getStatus());
        assertThrows(TransactionConflictException.class, () -> full.original().refund(TEN, ONE, date));
    }

    @Test
    void incomeRefundIsADebit() {
        Transaction income = Transaction.create(money, INCOME, "Receita", date, POSTED);
        assertEquals(REFUND_DEBIT, income.refund(ZERO, TEN, date).entry().getType());
        assertThrows(TransactionException.class, () -> income.refund(ZERO, ONE, date.minusDays(1)));
        assertThrows(TransactionException.class, () -> income.refund(ZERO, ZERO, date));
        assertThrows(TransactionException.class, () -> income.refund(ZERO, ONE.negate(), date));
    }

    @Test
    void importedEntriesCannotBeEdited() {
        Transaction imported = Transaction.restore(pending.getId(), money, EXPENSE, "Loja", date, POSTED,
                null, 1, br.com.ian.cf.domain.enums.TransactionSource.BANK_SYNC);
        assertThrows(TransactionConflictException.class, () -> imported.edit(1, money, EXPENSE, "Correção", date));
    }
}
