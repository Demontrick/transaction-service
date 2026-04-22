package com.integer.transaction.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionRequest {

    private String accountId;
    private BigDecimal amount;
    private String currency;
}