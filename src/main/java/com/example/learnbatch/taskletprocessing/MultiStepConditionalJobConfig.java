package com.example.learnbatch.taskletprocessing;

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
public class MultiStepConditionalJobConfig {

    @Bean
    public Job deliverPackageJob(JobRepository jobRepository,
                                 @Qualifier("pickPackage") Step pickPackage,
                                 @Qualifier("driveToAddress") Step driveToAddress,
                                 @Qualifier("customerSuccess") Step customerPresent,
                                 @Qualifier("customerFailure")Step customerAbsent) {
        return new JobBuilder("deliverPackageJob1", jobRepository)
                .start(pickPackage)
                .next(driveToAddress)
                .on("FAILED")
                .to(customerAbsent)
                .from(driveToAddress)
                .on("*")
                .to(customerPresent)
                .end()
                .build();
    }

    @Bean
    @Qualifier("pickPackage")
    public Step pickUpThePackage(JobRepository jobRepository) {
        return new StepBuilder(jobRepository).tasklet((contribution, context) -> {
            String datetime = context.getStepContext().getJobParameters().get("datetime").toString();
            String item = context.getStepContext().getJobParameters().get("item").toString();
            System.out.println("Picked up the item: " + item + " at time: " + datetime);
            return RepeatStatus.FINISHED;
        }).build();
    }

    @Bean
    @Qualifier("driveToAddress")
    public Step driveToSpecifiedAddress(JobRepository jobRepository) {
        return new StepBuilder(jobRepository).tasklet((contribution, context) -> {
            String address = context.getStepContext().getJobParameters().get("address").toString();
            System.out.println("The item was picked up and being delivered to" + address);
            Boolean isPresent = Boolean.parseBoolean(context.getStepContext().getJobParameters().get("isPresent").toString());
            if(!isPresent) {
                throw new RuntimeException("Customer failed to answer the door");
            }
            return RepeatStatus.FINISHED;
        }).build();
    }

    @Bean
    @Qualifier("customerSuccess")
    public Step handOverPackage(JobRepository jobRepository) {
        return new StepBuilder(jobRepository).tasklet((contribution, context) -> {
            System.out.println("The package was handed over to customer");
            return RepeatStatus.FINISHED;
        }).build();
    }

    @Bean
    @Qualifier("customerFailure")
    public Step leaveAtDoor(JobRepository jobRepository) {
        return new StepBuilder(jobRepository).tasklet((contribution, context) -> {
            System.out.println("Customer was absent. Package left at the door");
            return RepeatStatus.FINISHED;
        }).build();
    }

}
