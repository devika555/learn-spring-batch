package com.example.learnbatch.chunkprocessing;

import com.example.learnbatch.chunkprocessing.model.Person;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.listener.JobExecutionListener;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.support.ListItemReader;
import org.springframework.batch.infrastructure.item.support.ListItemWriter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

@Configuration
public class ChunkConfig {
    @Bean
    public ListItemReader<Person> itemReader() {
        Person person1 = new Person(1, "foo");
        Person person2 = new Person(2, "");
        System.out.println("Reading 2 objects of Person in item reader without transaction manager");
        return new ListItemReader<>(Arrays.asList(person1, person2));
    }

//    @Bean
//    public JsonItemReader<Person> jsonItemReader() {
//        return new JsonItemReaderBuilder<Person>().build();
//    }


    @Bean
    public ListItemWriter<Person> itemWriter() {
        System.out.println("Returning new Item writer");
        return new ListItemWriter<>();
    }



    @Bean(name = "chunkStep")
    public Step chunkStep(JobRepository jobRepository) throws Exception {
        System.out.println("Initializing chunk step");
        return new StepBuilder("step", jobRepository).<Person, Person>chunk(1)
                .reader(itemReader())
                .writer(itemWriter())
                .build();
    }

    @Bean
    public Job chunkJob(JobRepository jobRepository,
                        @Qualifier("chunkStep") Step step,
                        @Qualifier("jobCompletionListener") JobExecutionListener listener) throws Exception {
        System.out.println("Initializing chunk step");
        return new JobBuilder("chunkJob", jobRepository)
                .listener(listener)
                .start(step)
                .build();
    }

    @Bean("jobCompletionListener")
    public JobExecutionListener jobCompletionListener(ListItemWriter<Person> itemWriter) {
        return new JobExecutionListener() {
            @Override
            public void afterJob(JobExecution jobExecution) {
                List<Person> writtenItems = itemWriter.getWrittenItems();
                System.out.println("Total items written: " + writtenItems.size());
                System.out.println("Written items list: " + writtenItems);
            }
        };
    }
}
