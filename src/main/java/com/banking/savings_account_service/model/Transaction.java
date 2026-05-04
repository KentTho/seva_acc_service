package com.banking.savings_account_service.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.boot.jaxb.cfg.internal.TransactionTypeMarshalling;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Transaction Entity - Represents a deposit/withdrawal transaction.
 * Relationships: ManyToOne with Account.
 */
@Entity
@Table(name = "transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private TransactionType type;// DEPOSIT, WITHDRAWAL, etc.

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Many Transactions belong to One Account.
     * Fetch strategy: LAZY to avoid N+1 queries.
     * @JsonIgnore prevents infinite recursion in JSON serialization.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false, foreignKey = @ForeignKey(name = "fk_transaction_account"))
    @JsonIgnore
    private Account account;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum TransactionType{
        DEPOSIT,
        WITHDRAWAL,
        TRANSFER_IN,
        TRANSFER_OUT
    }
}
