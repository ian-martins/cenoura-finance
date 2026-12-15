package br.com.ian.cf.infrastructure.adapter.output.persistence.postgres;

import java.math.BigDecimal;
import java.util.UUID;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TransactionRepository implements PanacheRepositoryBase<TransactionEntity, UUID> {
    public BigDecimal refundedAmount(UUID id) {
        BigDecimal total = getEntityManager().createQuery(
                "select sum(t.amount) from TransactionEntity t where t.originalTransactionId = :id",
                BigDecimal.class).setParameter("id", id).getSingleResult();
        return total == null ? BigDecimal.ZERO : total;
    }
}
