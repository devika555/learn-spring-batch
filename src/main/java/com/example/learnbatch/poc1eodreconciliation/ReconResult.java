package com.example.learnbatch.poc1eodreconciliation;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record ReconResult(
        String tradeId,
        LocalDate reconDate,
        BigDecimal externalAmount,
        Instant processedAt
) {}