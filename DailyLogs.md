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


