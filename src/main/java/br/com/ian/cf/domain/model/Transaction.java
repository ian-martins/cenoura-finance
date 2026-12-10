package br.com.ian.cf.domain.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

import br.com.ian.cf.domain.enums.TransactionStatus;
import br.com.ian.cf.domain.enums.TransactionType;
import br.com.ian.cf.domain.valueobject.Money;

public class Transaction {

    //Dados imutaveis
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

    public void setId(){
        if(this.id != null){
            throw new IllegalArgumentException("Não é possivel alterar o Id da transação não nula");
        }
        this.id = UUID.randomUUID();
    }

    public Transaction confirm() {
        if (status != TransactionStatus.PENDING) {
            throw new IllegalStateException(
                    "Somente transações pendentes podem ser confirmadas");
        }
        return new Transaction(
                id,
                amount,
                type,
                description,
                date,
                TransactionStatus.POSTED);
    }

    public Transaction cancel() {
        if (status != TransactionStatus.PENDING) {
            throw new IllegalStateException(
                    "Somente transações pendentes podem ser canceladas");
        }

        return new Transaction(
                id,
                amount,
                type,
                description,
                date,
                TransactionStatus.CANCELLED);
    }

    public void print(int qtd) {
        for (int i = 0; i < qtd; i++) {
            System.out.println(getId());
            System.out.println(getAmount().amount() + " " + getAmount().currency());
            System.out.println(getType());
            System.out.println(getDate());
            System.out.println(getStatus());
            System.out.println(getDescription());
        }
    }

}
/*
*/