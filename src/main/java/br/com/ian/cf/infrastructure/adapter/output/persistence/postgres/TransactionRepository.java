package br.com.ian.cf.infrastructure.adapter.output.persistence.postgres;

import java.util.UUID;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

@ApplicationScoped
public class TransactionRepository implements PanacheRepositoryBase<TransactionEntity, UUID>{

    @Inject
    EntityManager entityManager;

    public Object updateStatus(UUID id, String status) {
        String sql = """
            update transactions set status = :status where id = :id;
        """;
        return (Object) entityManager.createNativeQuery(sql)
                .setParameter("id", id)
                .setParameter("status", status)
                .executeUpdate(); 

    }
}