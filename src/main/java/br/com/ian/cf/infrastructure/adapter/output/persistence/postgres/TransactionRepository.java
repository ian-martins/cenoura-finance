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

    public Object voltaDadoEspecifico(UUID id){
        String sql = """
            select description, amount, currency
            from transactions
            where id = :id
        """;
        return (Object) entityManager
                .createNativeQuery(sql)
                .setParameter("id", id);
    }
}