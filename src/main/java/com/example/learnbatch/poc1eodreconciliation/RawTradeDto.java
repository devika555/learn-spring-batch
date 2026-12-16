package com.example.learnbatch.poc1eodreconciliation;


import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;

public record RawTradeDto(
        @NotBlank(message = "trade_id is required")
        String tradeId,

        @NotNull(message = "external_ref_id is required")
        Long externalRefId,

        @NotBlank(message = "broker_code is required")
        String brokerCode,

        @NotBlank(message = "account_id is required")
        String accountId,

        @Pattern(regexp = "^(AAPL|MSFT|GOOGL|AMZN|NVDA|TSLA|META|JPM|V|NFLX)$", message = "Unsupported symbol")
        String symbol,

        @Pattern(regexp = "^(BUY|SELL)$", message = "Side must be BUY or SELL")
        String side,

        @NotNull(message = "quantity is required")
        @Positive(message = "quantity must be greater than zero")
        Integer quantity,

        @NotNull(message = "price is required")
        @DecimalMin(value = "0.0001", message = "price must be positive")
        BigDecimal price,

        @Pattern(regexp = "^(USD|EUR|GBP)$", message = "Unsupported currency")
        String currency,

        @NotNull(message = "execution_time is required")
        Instant executionTime,

        @Pattern(regexp = "^(EXECUTED|PARTIAL|CANCELLED)$", message = "Invalid status")
        String status
) {}
