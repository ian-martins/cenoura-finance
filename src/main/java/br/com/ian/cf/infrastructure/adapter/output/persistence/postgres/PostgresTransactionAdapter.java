package br.com.ian.cf.infrastructure.adapter.output.persistence.postgres;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.ian.cf.application.port.output.TransactionPersistencePort;
import br.com.ian.cf.domain.enums.TransactionStatus;
import br.com.ian.cf.domain.model.Transaction;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class PostgresTransactionAdapter implements TransactionPersistencePort {

    @Inject
    TransactionRepository transactionRepository;

    @Inject
    TransactionMapper mapper;

    @Override
    public Transaction create(Transaction transaction) {
        transactionRepository.persist(mapper.toEntity(transaction));
        return findById(transaction.getId()).get();
    }

    @Override
    public List<Transaction> createInLots(List<Transaction> transactions) {
        List<Transaction> returnTransactions = new ArrayList<>();
        for (Transaction transaction : transactions) {
            returnTransactions.add(create(transaction));
        }
        return returnTransactions;
    }

    @Override
    public List<Transaction> findAll() {
        return mapper.toTransactionList(transactionRepository.findAll().list());
    }

    @Override
    public Optional<Transaction> findById(UUID id) {
        return Optional.of(mapper.toTransaction(transactionRepository.findById(id)));
    }
    
    @Override
    public void updateStatus(UUID id, TransactionStatus status){
        TransactionEntity entity = transactionRepository.findById(id);
        //RETOMAR_AQUI_II
        entity.setStatus(status.name());
    }




    @Override
    public void delete(UUID id) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'delete'");
    }

}
