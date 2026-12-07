# Daily logs

# WEEK 1
## Day 1: 24/11/26
### Understand what is the bare minimum needed to run a Spring batch job.
- Maven Dependencies
- Required beans
- Different job repositories supported(Reosurceless vs RDBMS)

## Day 2: 25/11/26
### Write the first bare minimum job with tasklet that writes to sysout.
- Tasklet vs chunk processing
- Define a job using tasklet as step
- What are the parameters passed and why?

## Day 3: 26/11/26
### Use H2 database to store metadata and write the job using Reader -> Writer.
- H2 added to save the metadata about jobs
- Debug and check what metadata tables are added
- Simple reader writer flow steps for chunk processing job

## Day 4: 27/11/26
### Run Multiple jobs using qualifiers and property tags
- Add qualifiers to avoid conflicts when choosing the apt bean
- Add runtime env property to specify which job to run


# Week 2

## Day 1: 30/11/26
### Setup postgres and add the configuration to spring project and verify metadata tables

- Configure the drivers and the necessary properties to successfully connect to postgres
- Run the project to make sure the data source is automatically detected and all the metadata tables are created in postgres


## Day 2: 1/12/26
## Write an ItemReader, ItemProcessor and ItemWriter with writes 
- Added sql file to create necessary schema and tables to load the writes post processing of job. 
- Added job that read from a CSV in chunks, pass every chunk through processor and finally write to postgres table.

## Day 3: 2/12/26
## Added retry policy to the step and validated through unit tests
- Added exponential retry policy to the step. 
- Added tests to validate the same

## Day 4: 3/12/26
### Added skip policy

## Day 5: 4/12/26
### Added validator policy

# Week 3

## Day 1: 7/12/26
### Understand different status and how to use them
- Batch vs exit status and how it applies to Job and step executions.
- Difference between them and when to use one over other.