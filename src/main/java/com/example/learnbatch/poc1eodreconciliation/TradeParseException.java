package com.example.learnbatch.poc1eodreconciliation;

public class TradeParseException extends RuntimeException {

    private final String tradeId;
    private final String fieldName;
    private final String rawValue;

    public TradeParseException(String tradeId, String fieldName, String rawValue, String reason, Throwable cause) {
        super(String.format("Parse error on trade_id=[%s], field=[%s], value=[%s]: %s", tradeId, fieldName, rawValue, reason), cause);
        this.tradeId = tradeId;
        this.fieldName = fieldName;
        this.rawValue = rawValue;
    }

    public String getTradeId() { return tradeId; }
    public String getFieldName() { return fieldName; }
    public String getRawValue() { return rawValue; }
}
