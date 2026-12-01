package com.example.learnbatch.chunkprocessing.model;

public record Transaction (

    int transactionId,
    String accountNumber,
    String customerName,
    double amount,
     String currency,
     String status,
     String transactionDate
) {}
