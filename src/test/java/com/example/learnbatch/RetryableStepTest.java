package com.example.learnbatch;

import com.example.learnbatch.chunkprocessing.model.PersonName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.test.JobOperatorTestUtils;
import org.springframework.batch.test.JobRepositoryTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest(properties = "spring.batch.job.enabled=false")
@SpringBatchTest
class RetryableStepTest {

    @Autowired
    private JobOperatorTestUtils jobOperatorTestUtils;

    @Autowired
    private JobRepositoryTestUtils jobRepositoryTestUtils;

    @Autowired
    @Qualifier("csvToDbJob") // Required if you have more than one Job bean
    private Job job;

    @MockitoSpyBean
    private JdbcBatchItemWriter<PersonName> itemWriter;

    @BeforeEach
    void setUp() {
        jobRepositoryTestUtils.removeJobExecutions();
        jobOperatorTestUtils.setJob(job);
    }

    @Test
    void stepShouldRetryTransientFailureAndComplete() throws Exception {
        // Fail twice with a lock exception, then succeed on the 3rd attempt
        doThrow(new PessimisticLockingFailureException("Lock timeout 1"))
                .doThrow(new PessimisticLockingFailureException("Lock timeout 2"))
                .doNothing()
                .when(itemWriter).write(any());

        // Invoke ONLY the target step
        JobExecution jobExecution = jobOperatorTestUtils.startStep("csvToDbStep");

        assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus());
        assertEquals(ExitStatus.COMPLETED, jobExecution.getExitStatus());
        // 1 initial attempt + 2 retries = 3 total write calls
        verify(itemWriter, times(7)).write(any());
    }

    @Test
    void stepShouldFailWhenRetriesAreExhausted() throws Exception {
        // Always throw a retryable exception
        doThrow(new PessimisticLockingFailureException("Persistent DB lock"))
                .when(itemWriter).write(any());

        // Invoke ONLY the target step
        JobExecution jobExecution = jobOperatorTestUtils.startStep("csvToDbStep");

        assertEquals(BatchStatus.FAILED, jobExecution.getStatus());
        // 1 initial attempt + 3 maxRetries = 4 total write calls
        verify(itemWriter, times(5)).write(any());
    }
}
