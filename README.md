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
   - Key components: BatchAutoConfiguration, JobLauncherApplicationRunner, BatchProperties
2. Spring  batch infrastructure (spring-batch-infrastructure)
   - This provides the low-level building blocks, utilities, and standard implementations for reading, processing, and writing data, as well as retry and skip logic.
   - Key components: Built-in readers/writers (like FlatFileItemReader, JdbcCursorItemReader, JpaItemWriter), RepeatTemplate, and RetryTemplate.
3. Spring batch core (spring-batch-core)
   - This is the heart of the framework. It contains the core domain classes and runtime engine required to define, launch, and track batch jobs.
   - Key components: Job, Step, JobLauncher, JobRepository, ItemReader, ItemProcessor, and ItemWriter.

4. Spring JDBC & Transaction Management(spring-jdbc)
   - Spring Batch relies heavily on a relational database to persist job metadata (JobRepository tables like BATCH_JOB_INSTANCE and BATCH_STEP_EXECUTION) and manage chunk-oriented transactions.
   - Key components: JdbcTemplate and PlatformTransactionManager (you will also need to add a database driver like H2, PostgreSQL, or MySQL alongside the starter).


# Readers, Writers and Processors 


# ItemReaders (Data Input)

ItemReader implementations fetch data one item at a time from a source.

## File-Based Readers

**FlatFileItemReader**: Reads lines from flat files (CSV, fixed-width, delimited) and maps them to domain objects using a LineMapper.

**• MultiResourceItemReader**: Wraps another reader (like FlatFileItemReader) to sequentially read multiple files matching a wildcard pattern (e.g., data-*.csv).
**• StaxEventItemReader**: Uses StAX (Streaming API for XML) to read large XML files without loading the entire document into memory.
**• JsonItemReader**: Reads JSON arrays of objects in a streaming fashion using Jackson or Gson.

## Database Readers (Cursor vs. Paging)

• Cursor-based (streams rows over a single open database connection; fast, low memory, not thread-safe):
**• JdbcCursorItemReader** (uses standard JDBC ResultSet)
**• HibernateCursorItemReader** (uses Hibernate sessions)
**• StoredProcedureItemReader** (reads output from a database stored procedure)
• Paging-based (executes separate queries per page; slightly slower, thread-safe, ideal for multi-threaded steps):
**• JdbcPagingItemReader**
**• JpaPagingItemReader**
**• MongoPagingItemReader**

## Messaging, Collections & Utilities

**• JmsItemReader / AmqpItemReader / KafkaItemReader:** Consumes messages from JMS queues, RabbitMQ, or Apache Kafka topics.
**• ListItemReader / IteratorItemReader**: Reads from in-memory Java collections (commonly used in unit tests or small datasets).
**• SynchronizedItemStreamReader**: A thread-safe wrapper that synchronizes .read() calls when running multi-threaded steps with non-thread-safe readers.

# ItemProcessors (Transformation & Filtering)

ItemProcessor<I, O> takes an input item I, applies business logic, and returns an output item O. Returning null tells Spring Batch to filter out (drop) that item so it never reaches the writer.
**• PassThroughItemProcessor**: Returns the item unchanged. Used when no transformation is needed between reading and writing.
**• ValidatingItemProcessor**: Validates items using a Spring Validator (such as JSR-303/380 Bean Validation). Depending on configuration, invalid items can either throw a ValidationException (which can be skipped) or be silently filtered out.
**• CompositeItemProcessor**: Chains multiple ItemProcessor implementations together sequentially, passing the output of one processor as the input to the next.
**• FunctionItemProcessor**: Adapts a standard Java java.util.function.Function<I, O> into an ItemProcessor for quick, inline lambda transformations.
**• ScriptItemProcessor**: Evaluates an external script (e.g., Groovy, JavaScript) to transform items dynamically.
**• ClassifierCompositeItemProcessor**: Uses a Classifier to route each item to a different ItemProcessor based on the item's attributes or type.

# ItemWriters (Data Output)

ItemWriter implementations receive a Chunk (a list of processed items) and persist or send them in bulk for efficiency.

## File-Based Writers

**• FlatFileItemWriter**: Writes objects to CSV or fixed-width text files using a LineAggregator.
**• MultiResourceItemWriter**: Splits output across multiple files once a configured item limit per file is reached.
**• StaxEventItemWriter**: Marshals objects into XML elements and streams them to an XML file.
**• JsonFileItemWriter**: Writes objects out as a formatted JSON array.

# Database Writers

**• JdbcBatchItemWriter**: Executes batch SQL INSERT, UPDATE, or DELETE statements using JDBC batching for high throughput.
**• JpaItemWriter**: Persists or merges JPA entities using an EntityManager.
**• RepositoryItemWriter**: Delegates persistence to a Spring Data CrudRepository (e.g., calling saveAll()).
**• MongoItemWriter**: Saves or updates documents in MongoDB in bulk.

Messaging & Routing Writers

• JmsItemWriter / AmqpItemWriter / KafkaItemWriter**:** Publishes processed items as messages to a queue or topic.
**• CompositeItemWriter**: Sends the same chunk of items to multiple writers sequentially (e.g., writing to a database and publishing an event to Kafka).
**• ClassifierCompositeItemWriter**: Routes individual items within a chunk to different writers based on custom classification rules (e.g., routing valid orders to one table and flagged orders to another).


## Fault tolerance in Spring Batch

### 1. Retry Mechanism (Handling Transient Errors)
  - Retry Limits and Exceptions. Enables fault tolerance on a chunk-oriented step using .faultTolerant(), specify the maximum attempts with .retryLimit(), and defines which exceptions trigger a retry using .retry(Exception.class)
- Backoff Policies. configures a BackOffPolicy (such as ExponentialBackOffPolicy or FixedBackOffPolicy) to introduce a waiting period between retry attempts so the downstream system has time to recover.
- Custom Retry Policies. For complex conditions,  implements a custom RetryPolicy or RetryListener to log or trigger alerts on failed attempts.


### 2.  Skip Mechanism (Handling Bad Data)
- **Skip Limits and Exceptions.** You set a threshold for acceptable errors using .skipLimit() and specify skippable exceptions with .skip() (e.g., FlatFileParseException). You can also explicitly exclude fatal errors using .noSkip()
- **Custom Skip Policies.** If a static skip limit isn't enough, you can implement the SkipPolicy interface (or use built-in ones like AlwaysSkipItemSkipPolicy) to dynamically decide whether an exception should be skipped at runtime.
- **Skip Listeners.** Implementing a SkipListener lets you capture skipped records during reading, processing, or writing and route them to a dead-letter table or error log for manual review.


### 3. Listeners and Flow Control
- **Execution Listeners.** Using StepExecutionListener or JobExecutionListener, you can intercept failures to clean up temporary files, release locks, or send failure notifications.
- **Conditional Step Flows.** Within a job definition, you can route execution based on exit statuses (e.g., .on("FAILED").to(recoveryStep())), allowing a fallback step to run automatically when a primary step fails

# Exit status handling 
# Batch vs exit status in Job and step executions

## 1. Batch are fixed enum that define whether a job could be restarted.
   ###   Common batch status:  STARTING, STARTED, STOPPING, STOPPED, FAILED, COMPLETED, ABANDONED, UNKNOWN
## 2. Exit status helps with conditional routing between steps and an extensible class allowing custom status definitions. 
   ### Common exit status: EXECUTING, COMPLETED, NOOP, FAILED, STOPPED, UNKNOWN, or any custom string

# Multistep execution

