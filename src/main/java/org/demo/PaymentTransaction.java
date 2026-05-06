package org.demo;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
public class PaymentTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private long id;
    private String transactionId;

    @Column(unique = true)
    private String idempotencyKey;

    private long receiverId;
    private long senderId;
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private Status status;

    private LocalDateTime timestamp;

    protected PaymentTransaction(){}; // Hibernate needs this
    public PaymentTransaction(String transactionId, String idempotencyKey,long receiverId, long senderId, BigDecimal amount, Status status, LocalDateTime timestamp){
        this.transactionId = transactionId;
        this.idempotencyKey = idempotencyKey;
        this.receiverId = receiverId;
        this.senderId = senderId;
        this.amount = amount;
        this.status = status;
        this.timestamp = timestamp;
    }
    public long getId(){
        return id;
    }

    public String getTransactionId(){
        return transactionId;
    }

    public long getReceiverId(){
        return receiverId;
    }

    public long getSenderId(){
        return senderId;
    }

    public BigDecimal getAmount(){
        return amount;
    }

    public Status getStatus(){
        return status;
    }

    public LocalDateTime getTimestamp(){
        return timestamp;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }
}
