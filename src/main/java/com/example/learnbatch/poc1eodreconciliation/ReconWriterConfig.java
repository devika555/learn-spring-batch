package com.example.learnbatch.poc1eodreconciliation;

import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;

import javax.sql.DataSource;
import java.sql.Timestamp;

@Configuration
public class ReconWriterConfig {

    private static final String INSERT_SQL = """
            INSERT INTO springbatch.recon_result (
                trade_id,
                recon_date,
                external_amount,
                processed_at
            ) VALUES (
                :tradeId,
                :reconDate,
                :externalAmount,
                :processedAt
            ) ON CONFLICT (trade_id, recon_date) DO NOTHING
            """;

    @Bean
    @Qualifier("reconWriter")
    public JdbcBatchItemWriter<ReconResult> reconWriter(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<ReconResult>()
                .dataSource(dataSource)
                .sql(INSERT_SQL)
                .itemSqlParameterSourceProvider(item -> new MapSqlParameterSource()
                        .addValue("tradeId", item.tradeId())
                        .addValue("reconDate", item.reconDate())
                        .addValue("externalAmount", item.externalAmount())
                        .addValue("processedAt", item.processedAt() == null
                                ? null
                                : Timestamp.from(item.processedAt())))
                .assertUpdates(false)
                .build();
    }
}