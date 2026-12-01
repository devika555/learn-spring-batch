CREATE SCHEMA IF NOT EXISTS springbatch;


CREATE TABLE IF NOT EXISTS springbatch.people  (
                            person_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                         first_name VARCHAR(20),
                         last_name VARCHAR(20)
);
