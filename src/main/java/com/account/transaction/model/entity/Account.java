package com.account.transaction.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "accounts")
@Getter
@Setter
public class Account {
    @Id
    @Column(name = "account_id")
    private Long accountId;

    @Column(name = "balance", nullable = false, precision = 20, scale = 8)
    private BigDecimal balance;
}
