package com.example.learnbatch;

import org.springframework.batch.core.job.Job;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

@SpringBootApplication
public class LearnbatchApplication {

    public static void main(String[] args) {
        ApplicationContext applicationContext = SpringApplication.run(LearnbatchApplication.class, args);
        applicationContext.containsBean("sampleJob");

        //applicationContext.getBean("SimpleJobRepository");
    }

}
