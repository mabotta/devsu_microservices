CREATE SCHEMA IF NOT EXISTS account_data;

CREATE TABLE account_data.customer_reference
(
    customer_id       UUID         NOT NULL,
    first_name        VARCHAR(100) NOT NULL,
    last_name         VARCHAR(100) NOT NULL,
    active            BOOLEAN      NOT NULL,
    aggregate_version BIGINT       NOT NULL,
    updated_at        TIMESTAMPTZ  NOT NULL,
    CONSTRAINT pk_customer_reference PRIMARY KEY (customer_id),
    CONSTRAINT ck_customer_reference_version CHECK (aggregate_version > 0)
);

CREATE TABLE account_data.account
(
    id              UUID          NOT NULL,
    account_number  VARCHAR(34)   NOT NULL,
    account_type    VARCHAR(20)   NOT NULL,
    initial_balance NUMERIC(19,2) NOT NULL,
    current_balance NUMERIC(19,2) NOT NULL,
    status          VARCHAR(20)   NOT NULL,
    customer_id     UUID          NOT NULL,
    created_at      TIMESTAMPTZ   NOT NULL,
    updated_at      TIMESTAMPTZ   NOT NULL,
    CONSTRAINT pk_account PRIMARY KEY (id),
    CONSTRAINT uq_account_number UNIQUE (account_number),
    CONSTRAINT fk_account_customer_reference FOREIGN KEY (customer_id)
        REFERENCES account_data.customer_reference (customer_id),
    CONSTRAINT ck_account_type CHECK (account_type IN ('SAVINGS', 'CHECKING')),
    CONSTRAINT ck_account_status CHECK (status IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT ck_account_initial_balance CHECK (initial_balance >= 0),
    CONSTRAINT ck_account_current_balance CHECK (current_balance >= 0)
);

CREATE TABLE account_data.financial_transaction
(
    id                         UUID          NOT NULL,
    transaction_date           TIMESTAMPTZ   NOT NULL,
    transaction_type           VARCHAR(20)   NOT NULL,
    amount                     NUMERIC(19,2) NOT NULL,
    balance_after_transaction  NUMERIC(19,2) NOT NULL,
    account_id                 UUID          NOT NULL,
    idempotency_key            UUID          NOT NULL,
    CONSTRAINT pk_financial_transaction PRIMARY KEY (id),
    CONSTRAINT uq_transaction_idempotency_key UNIQUE (idempotency_key),
    CONSTRAINT fk_transaction_account FOREIGN KEY (account_id)
        REFERENCES account_data.account (id),
    CONSTRAINT ck_transaction_type CHECK (transaction_type IN ('DEPOSIT', 'WITHDRAWAL', 'COMPENSATION')),
    CONSTRAINT ck_transaction_amount CHECK (amount <> 0),
    CONSTRAINT ck_transaction_balance CHECK (balance_after_transaction >= 0)
);

CREATE TABLE account_data.processed_event
(
    event_id          UUID        NOT NULL,
    aggregate_id      UUID        NOT NULL,
    aggregate_version BIGINT      NOT NULL,
    processed_at      TIMESTAMPTZ NOT NULL,
    CONSTRAINT pk_processed_event PRIMARY KEY (event_id)
);

CREATE INDEX ix_account_customer_id ON account_data.account (customer_id);
CREATE INDEX ix_transaction_account_date
    ON account_data.financial_transaction (account_id, transaction_date, id);
CREATE INDEX ix_processed_event_aggregate ON account_data.processed_event (aggregate_id, aggregate_version);
