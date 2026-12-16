package com.example.learnbatch.poc1eodreconciliation;

import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

@Component
public class ReconProcessor implements ItemProcessor<RawTradeDto, ReconResult> {

    @Override
    public ReconResult process(RawTradeDto raw) {
        BigDecimal externalAmount = raw.price().multiply(BigDecimal.valueOf(raw.quantity()));
        LocalDate reconDate = raw.executionTime().atZone(ZoneOffset.UTC).toLocalDate();

        return new ReconResult(raw.tradeId(), reconDate, externalAmount, Instant.now());
    }
}