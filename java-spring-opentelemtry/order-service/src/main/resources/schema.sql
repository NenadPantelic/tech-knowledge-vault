CREATE SCHEMA IF NOT EXISTS "order";

CREATE TABLE IF NOT EXISTS "order"."order"(
    id           bigint NOT NULL,
    customer_id  bigint NULL,
    order_date   timestamptz(6) NULL,
    total_amount numeric(38, 2) NULL,
    CONSTRAINT order_pkey PRIMARY KEY (id)
)