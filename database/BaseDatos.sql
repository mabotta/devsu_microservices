-- Reference runner for a fresh local PostgreSQL instance.
-- Flyway migrations are the only source of truth for table and constraint evolution.
-- Run with a PostgreSQL administrator using psql -f database/BaseDatos.sql.
CREATE DATABASE customers;
CREATE DATABASE accounts;

\connect customers
\ir ../customers-service/src/main/resources/db/migration/V1__create_customer_schema.sql

\connect accounts
\ir ../accounts-service/src/main/resources/db/migration/V1__create_account_schema.sql
