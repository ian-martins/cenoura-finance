package br.com.ian.cf.domain.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

import br.com.ian.cf.domain.enums.TransactionStatus;
import br.com.ian.cf.domain.enums.TransactionType;
import br.com.ian.cf.domain.valueobject.Money;

public class Transaction {

    // Dados imutaveis
    private UUID id;
    private Money amount;
    private TransactionType type;

    // Verificar mudanças
    private final LocalDate date;

    // Dados mutaveis
    private TransactionStatus status;
    private String description;

    public Transaction(
            UUID id,
            Money amount,
            TransactionType type,
            String description,
            LocalDate date,
            TransactionStatus status) {

        this.id = id;
        this.amount = Objects.requireNonNull(amount, "O valor é obrigatório");
        this.type = Objects.requireNonNull(type, "O tipo é obrigatório");
        this.date = Objects.requireNonNull(date, "A data é obrigatória");
        this.status = Objects.requireNonNull(status, "O status é obrigatório");

        if (!amount.isPositive()) {
            throw new IllegalArgumentException(
                    "O valor da transação deve ser positivo");
        }

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(
                    "A descrição da transação é obrigatória");
        }
        this.description = description.trim();
    }

    public UUID getId() {
        return id;
    }

    public Money getAmount() {
        return amount;
    }

    public TransactionType getType() {
        return type;
    }

    public LocalDate getDate() {
        return date;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public String getDescription() {
        return description;
    }
    
    //SETTERS
    public void setId() {
        if (this.id != null) {
            throw new IllegalArgumentException("Não é possivel alterar o Id da transação não nulo");
        }
        this.id = UUID.randomUUID();
    }

    private void setStatus(TransactionStatus status) {
        this.status = status;
    }

    /**
     * Altera estado da transação para POSTED
     * 
     * @return
     */
    public Transaction confirm() {
        if (status != TransactionStatus.PENDING) {
            throw new IllegalStateException(
                    "Somente transações pendentes podem ser confirmadas");
        }
        setStatus(TransactionStatus.POSTED);
        return new Transaction(
                id,
                amount,
                type,
                description,
                date,
                status);
    }

    /**
     * Altera estado da transação para CANCELLED
     * 
     * @return
     */
    public Transaction cancel() {
        if (status != TransactionStatus.PENDING) {
            throw new IllegalStateException(
                    "Somente transações pendentes podem ser canceladas");
        }
        setStatus(TransactionStatus.CANCELLED);
        return new Transaction(
                id,
                amount,
                type,
                description,
                date,
                status);
    }

    /**
     * Altera estado da transação para REFUNDED
     * 
     * @return
     */
    public Transaction refund() {
        if (status != TransactionStatus.PENDING && status != TransactionStatus.POSTED) {
            throw new IllegalStateException(
                    "Transações desse tipo não podem ser reembolsadas");
        }
        setStatus(TransactionStatus.REFUNDED);
        return new Transaction(
                id,
                amount,
                type,
                description,
                date,
                status);
    }

    public void print() {
            System.out.println(getId());
            System.out.println(getAmount().amount() + " " + getAmount().currency());
            System.out.println(getType());
            System.out.println(getDate());
            System.out.println(getStatus());
            System.out.println(getDescription());
    }

}
/*
*/