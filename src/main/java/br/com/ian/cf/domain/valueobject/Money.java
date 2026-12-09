package br.com.ian.cf.domain.valueobject;


import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

public record Money(
    BigDecimal amount, 
    Currency currency
) {

    public Money {
        Objects.requireNonNull(amount, "O valor não pode ser nulo");
        Objects.requireNonNull(currency, "A moeda não pode ser nula");
    }

    public Money add(Money other) {
        validateCurrency(other);
        return new Money(amount.add(other.amount), currency);
    }

    public Money subtract(Money other) {
        validateCurrency(other);
        return new Money(amount.subtract(other.amount), currency);
    }

    public Money negate() {
        return new Money(amount.negate(), currency);
    }

    public boolean isPositive() {
        return amount.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean isNegative() {
        return amount.compareTo(BigDecimal.ZERO) < 0;
    }

    public boolean isZero() {
        return amount.compareTo(BigDecimal.ZERO) == 0;
    }

    private void validateCurrency(Money other) {
        Objects.requireNonNull(other, "O valor monetário não pode ser nulo");

        if (!currency.equals(other.currency)) {
            throw new IllegalArgumentException(
                "Não é possível operar valores de moedas diferentes"
            );
        }
    }
}
