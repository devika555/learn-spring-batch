CREATE SCHEMA IF NOT EXISTS springbatch;


CREATE TABLE IF NOT EXISTS springbatch.people  (
                            person_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                         first_name VARCHAR(20),
                         last_name VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS springbatch.recon_result (
    trade_id            VARCHAR(64)    NOT NULL,
    recon_date          DATE           NOT NULL,
    external_amount     NUMERIC(19,4),
    processed_at        TIMESTAMP      NOT NULL,
    PRIMARY KEY (trade_id, recon_date)
);