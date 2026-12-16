package com.example.learnbatch.poc1eodreconciliation;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.core.task.TaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

import java.io.File;
import java.net.URISyntaxException;
import java.net.URL;

// This is a POC for mimicking end of day reconciliation
@Configuration
public class TradeReconJobConfig {

    @Bean
    public Job tradeReconJob(JobRepository jobRepository, @Qualifier("managerStep") Step managerStep) {
        return new JobBuilder("eodTradeReconJob", jobRepository)
                .start(managerStep)
                .build();
    }

    @Bean
    @Qualifier("managerStep")
    public Step managerStep(JobRepository jobRepository,
                            ByteRangePartitioner byteRangePartitioner,
                            @Qualifier("reconStep") Step workerStep,
                            TaskExecutor partitionTaskExecutor) {
        return new StepBuilder("managerStep", jobRepository)
                .partitioner("reconStep", byteRangePartitioner)   // <-- here
                .step(workerStep)
                .gridSize(8)
                .taskExecutor(partitionTaskExecutor)
                .build();
    }

    @Bean
    @Qualifier("reconStep")
    public Step reconStep(JobRepository jobRepository,
                          PlatformTransactionManager transactionManager,
                          @Qualifier("partitionedTradeReader") FlatFileItemReader<RawTradeDto> tradeReader,
                          @Qualifier("reconWriter") JdbcBatchItemWriter<ReconResult> reconWriter,
                          ItemProcessor<RawTradeDto, ReconResult> itemProcessor) {
        return new StepBuilder("reconStep", jobRepository)
                .<RawTradeDto, ReconResult>chunk(10) // Commits every 10 records
                .transactionManager(transactionManager)
                .reader(tradeReader)
                .writer(reconWriter)
                .processor(itemProcessor)
                .build();
    }

    @Bean
    public TaskExecutor partitionTaskExecutor() {
        SimpleAsyncTaskExecutor executor = new SimpleAsyncTaskExecutor("recon-part-");
        executor.setConcurrencyLimit(8);
        return executor;
    }

    @Bean
    public ByteRangePartitioner byteRangePartitioner() throws URISyntaxException {
        URL resource = getClass().getClassLoader().getResource("external_broker_trades.csv");
        if (resource == null) {
            throw new IllegalArgumentException("File not found in resources!");
        }

        File file = new File(resource.toURI());
        return new ByteRangePartitioner(file);
    }
}

