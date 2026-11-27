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