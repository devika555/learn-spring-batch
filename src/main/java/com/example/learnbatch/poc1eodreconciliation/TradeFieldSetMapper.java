package com.example.learnbatch.poc1eodreconciliation;


import org.springframework.batch.infrastructure.item.file.mapping.FieldSetMapper;
import org.springframework.batch.infrastructure.item.file.transform.FieldSet;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.format.DateTimeParseException;

public class TradeFieldSetMapper implements FieldSetMapper<RawTradeDto> {

    @Override
    public RawTradeDto mapFieldSet(FieldSet fs) {
        String tradeId = fs.readString("trade_id").trim();

        Long externalRefId = parseLong(fs.readString("external_ref_id"), "external_ref_id", tradeId);
        Integer quantity = parseInteger(fs.readString("quantity"), "quantity", tradeId);
        BigDecimal price = parseBigDecimal(fs.readString("price"), "price", tradeId);
        Instant executionTime = parseInstant(fs.readString("execution_time"), "execution_time", tradeId);

        return new RawTradeDto(
                tradeId,
                externalRefId,
                fs.readString("broker_code").trim(),
                fs.readString("account_id").trim(),
                fs.readString("symbol").trim(),
                fs.readString("side").trim(),
                quantity,
                price,
                fs.readString("currency").trim(),
                executionTime,
                fs.readString("status").trim()
        );
    }

    private Long parseLong(String raw, String field, String tradeId) {
        if (raw == null || raw.isBlank()) return null;
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException ex) {
            throw new TradeParseException(tradeId, field, raw, "Invalid Long format", ex);
        }
    }

    private Integer parseInteger(String raw, String field, String tradeId) {
        if (raw == null || raw.isBlank()) return null;
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ex) {
            throw new TradeParseException(tradeId, field, raw, "Invalid Integer format", ex);
        }
    }

    private BigDecimal parseBigDecimal(String raw, String field, String tradeId) {
        if (raw == null || raw.isBlank()) return null;
        try {
            return new BigDecimal(raw.trim());
        } catch (NumberFormatException ex) {
            throw new TradeParseException(tradeId, field, raw, "Invalid BigDecimal format", ex);
        }
    }

    private Instant parseInstant(String raw, String field, String tradeId) {
        if (raw == null || raw.isBlank()) return null;
        try {
            return Instant.parse(raw.trim());
        } catch (DateTimeParseException ex) {
            throw new TradeParseException(tradeId, field, raw, "Invalid ISO-8601 timestamp", ex);
        }
    }
}
