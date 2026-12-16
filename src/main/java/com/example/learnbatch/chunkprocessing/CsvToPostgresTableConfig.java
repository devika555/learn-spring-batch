package com.example.learnbatch.chunkprocessing;

import com.example.learnbatch.chunkprocessing.model.PersonName;
import com.example.learnbatch.chunkprocessing.processors.PersonItemProcessor;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.retry.RetryPolicy;
import org.springframework.dao.PessimisticLockingFailureException;

import javax.sql.DataSource;
import java.time.Duration;

@Configuration
public class CsvToPostgresTableConfig {

    @Bean
    public FlatFileItemReader<PersonName> reader() {
        return new FlatFileItemReaderBuilder<PersonName>()
                .name("personItemReader")
                .resource(new ClassPathResource("sample-data.csv"))
                .delimited()
                .names("firstName", "lastName")
                .targetType(PersonName.class)
                .build();
    }

    @Bean
    public PersonItemProcessor processor() {
        return new PersonItemProcessor();
    }

    @Bean
    public JdbcBatchItemWriter<PersonName> writer(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<PersonName>()
                .sql("INSERT INTO springbatch.people (first_name, last_name) VALUES (:firstName, :lastName)")
                .dataSource(dataSource)
                .beanMapped()
                .build();
    }

    @Bean(name = "csvToDbStep")
    @Qualifier("csvToDbStep")
    public Step csvToDbStep(JobRepository jobRepository,
                            ItemReader<PersonName> itemReader,
                            PersonItemProcessor personItemProcessor,
                            JdbcBatchItemWriter<PersonName> itemWriter) throws Exception {

        RetryPolicy retryPolicy = RetryPolicy.builder()
                .maxRetries(4)
                .delay(Duration.ofSeconds(1))      // Initial wait before 1st retry (1s)
                .multiplier(2.0)                   // Doubles the delay on each subsequent attempt (1s -> 2s -> 4s -> 8s)
                .maxDelay(Duration.ofSeconds(10))  // Caps the maximum wait time between retries
                .jitter(Duration.ofMillis(200))    // Optional: adds random variance to prevent thundering herd
                .includes(PessimisticLockingFailureException.class)
                .build();

        return new StepBuilder("csvToDbStep", jobRepository).<PersonName, PersonName>chunk(1)
                .reader(itemReader)
                .processor(personItemProcessor)
                .writer(itemWriter)
                .faultTolerant()
                .retryPolicy(retryPolicy)
                .build();
    }

    @Bean
    public Job csvToDbJob(JobRepository jobRepository,
                        @Qualifier("csvToDbStep") Step step) throws Exception {
        return new JobBuilder("csvToDb", jobRepository)
                .start(step)
                .build();
    }
}
