package com.example.learnbatch.poc1eodreconciliation;

import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.infrastructure.item.file.transform.DelimitedLineTokenizer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.InputStreamResource;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;

@Configuration
public class PartitionedTradeReaderConfig {

    private static final String[] CSV_COLUMNS = {
            "trade_id", "external_ref_id", "broker_code", "account_id",
            "symbol", "side", "quantity", "price", "currency",
            "execution_time", "status"
    };

    @Bean
    @Qualifier("partitionedTradeReader")
    @StepScope
    public FlatFileItemReader<RawTradeDto> partitionedTradeReader(
            @Value("#{stepExecutionContext['filePath']}") String filePath,
            @Value("#{stepExecutionContext['startByte']}") long startByte,
            @Value("#{stepExecutionContext['endByte']}") long endByte,
            @Value("#{stepExecutionContext['skipHeader']}") String skipHeader,
            @Value("#{stepExecutionContext['partitionIndex']}") int partitionIndex) throws IOException {

        System.out.println(String.format("Reading from %d to %d. Skipping header = %s, partition index = %d",
                startByte, endByte, skipHeader, partitionIndex));

        long sliceLength = endByte - startByte;
        FileInputStream fis = new FileInputStream(filePath);
        FileChannel channel = fis.getChannel();
        channel.position(startByte); // Seek directly to partition start offset

        BoundedInputStream boundedStream = new BoundedInputStream(fis, sliceLength);

        DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer(",");
        tokenizer.setNames(CSV_COLUMNS);
        tokenizer.setStrict(true); // Throws IncorrectTokenCountException on truncated rows

        DefaultLineMapper<RawTradeDto> lineMapper = new DefaultLineMapper<>();
        lineMapper.setLineTokenizer(tokenizer);
        lineMapper.setFieldSetMapper(new TradeFieldSetMapper());
        lineMapper.afterPropertiesSet();

        FlatFileItemReader<RawTradeDto> reader = new FlatFileItemReader<>(lineMapper);
        reader.setName("tradeReader-partition-" + partitionIndex);
        reader.setResource(new InputStreamResource(boundedStream));
        reader.setEncoding(StandardCharsets.UTF_8.name());
        reader.setLinesToSkip(skipHeader.equals("true") ? 1 : 0);
        reader.setStrict(true);
        // Disable state saving per line for maximum throughput; partition restarts from startByte on failure
        reader.setSaveState(false);

        return reader;
    }
}
