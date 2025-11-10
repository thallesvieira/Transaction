package com.account.transaction.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "transaction_log")
@Getter
@Setter
public class TransactionLog {
    @Id
    @GeneratedValue
    private Long id;

    private Long sourceAccountId;

    private Long destinationAccountId;

    @Column(precision = 20, scale = 8)
    private BigDecimal amount;

    private LocalDateTime createdAt;

    @PrePersist
    public void pre() { createdAt = LocalDateTime.now(); }
}
