package com.example.learnbatch.taskletprocessing.config;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TaskletConfig {

    @Bean
    public Job taskletJob(JobRepository jobRepository, @Qualifier("taskletStep") Step sampleStep) {
        return new JobBuilder("taskletJob", jobRepository)
                .start(sampleStep)
                .build();
    }

    @Bean
    @Qualifier("taskletStep")
    public Step taskletStep(JobRepository jobRepository) {
        return new StepBuilder(jobRepository).tasklet((contribution, context) -> {
            System.out.println("Starting up the job with a tasklet");
            return RepeatStatus.FINISHED;
        }).build();
    }
}
