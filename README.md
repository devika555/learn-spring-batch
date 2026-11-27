# Learning batch and its most used features

## Bare minimum requirements for spring batch
1. To turn a standard Spring Boot application into a Spring Batch application, add the spring-boot-starter-batch dependency, configure a datasource for job metadata, and define a Job bean with at least one Step.
2. Starting with Spring Boot 4.0 (released in late 2025) and Spring Batch 6, Spring Batch no longer requires a DataSource or relational database by default. spring-boot-starter-batch now automatically configures ResourcelessJobRepository and ResourcelessTransactionManager.To get the traditional BATCH_* database tables back in Spring Boot 4+, you must explicitly add spring-boot-starter-batch-jdbc along with a database driver like H2 or PostgreSQL.

Properties: 
3. spring.batch.job.enabled=true lets Spring Boot launch the configured job at application startup. Set it to false when a scheduler or another launcher owns execution


## Definitions
### Job
The definition of a batch process, including its steps and how they are connected
### JobInstance
One unit of work identified by the job name and its identifying parameter values, which can require more than one attempt to complete
### JobExecution
One attempt to run a job instance, recording its outcome and execution details
### Step
A distinct phase of a job
### StepExecution
One attempt to execute a step, with its status, counts, and checkpoint state

## Major batch packages 
1. Spring boot batch(spring-boot-batch)
   - This is the internal Spring Boot auto-configuration module (introduced in Spring Boot 4.0) that automatically wires Spring Batch into a Spring Boot application. It eliminates boilerplate setup by configuring the batch infrastructure beans and automatically launching jobs on startup.
     • Key components: BatchAutoConfiguration, JobLauncherApplicationRunner, BatchProperties
2. Spring  batch infrastructure (spring-batch-infrastructure)
   - This provides the low-level building blocks, utilities, and standard implementations for reading, processing, and writing data, as well as retry and skip logic.
     • Key components: Built-in readers/writers (like FlatFileItemReader, JdbcCursorItemReader, JpaItemWriter), RepeatTemplate, and RetryTemplate.
3. Spring batch core (spring-batch-core)
   - This is the heart of the framework. It contains the core domain classes and runtime engine required to define, launch, and track batch jobs.
     • Key components: Job, Step, JobLauncher, JobRepository, ItemReader, ItemProcessor, and ItemWriter.

4. Spring JDBC & Transaction Management(spring-jdbc)
  - Spring Batch relies heavily on a relational database to persist job metadata (JobRepository tables like BATCH_JOB_INSTANCE and BATCH_STEP_EXECUTION) and manage chunk-oriented transactions.
   • Key components: JdbcTemplate and PlatformTransactionManager (you will also need to add a database driver like H2, PostgreSQL, or MySQL alongside the starter).

