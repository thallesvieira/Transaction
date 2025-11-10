package com.account.transaction.dto;

public record TransactionRequest(Long source_account_id, Long destination_account_id, String amount) {}
