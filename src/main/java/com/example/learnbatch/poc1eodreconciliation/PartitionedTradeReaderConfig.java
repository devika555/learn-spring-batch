package com.example.learnbatch.poc1eodreconciliation;

import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.file.transform.DelimitedLineTokenizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Path;

@Configuration
public class PartitionedTradeReaderConfig {

    private static final String[] CSV_COLUMNS = {
            "trade_id", "external_ref_id", "broker_code", "account_id",
            "symbol", "side", "quantity", "price", "currency",
            "execution_time", "status"
    };

    @Bean
    @StepScope
    public ByteRangeLineReader partitionedTradeReader(      // concrete type, so it's registered as an ItemStream
                                                            @Value("#{stepExecutionContext['filePath']}") String filePath,
                                                            @Value("#{stepExecutionContext['startByte']}") long startByte,
                                                            @Value("#{stepExecutionContext['endByte']}") long endByte,
                                                            @Value("#{stepExecutionContext['skipHeader']}") String skipHeader,
                                                            @Value("#{stepExecutionContext['partitionIndex']}") int partitionIndex) throws IOException {

        long alignedStart;
        long alignedEnd;
        try (RandomAccessFile raf = new RandomAccessFile(filePath, "r")) {
            long size = raf.length();
            alignedStart = alignToLineStart(raf, startByte, size);
            alignedEnd   = alignToLineStart(raf, endByte, size);
        }

        DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer(",");
        tokenizer.setNames(CSV_COLUMNS);
        tokenizer.setStrict(true);

        return new ByteRangeLineReader(Path.of(filePath), alignedStart, alignedEnd,
                "true".equals(skipHeader), tokenizer, new TradeFieldSetMapper());
    }

    static long alignToLineStart(RandomAccessFile raf, long offset, long fileSize) throws IOException {
        if (offset <= 0) return 0;
        if (offset >= fileSize) return fileSize;

        raf.seek(offset - 1);                 // look at the previous byte too
        int b;
        while ((b = raf.read()) != -1) {
            if (b == '\n') {
                return raf.getFilePointer();  // first byte after the newline
            }
        }
        return fileSize;                      // no newline found: the rest is one unterminated last line
    }
}
