CREATE SCHEMA IF NOT EXISTS customer_data;

CREATE TABLE customer_data.person
(
    id           UUID         NOT NULL,
    first_name   VARCHAR(100) NOT NULL,
    last_name    VARCHAR(100) NOT NULL,
    gender       VARCHAR(20)  NOT NULL,
    age          INTEGER      NOT NULL,
    id_number    VARCHAR(32)  NOT NULL,
    address      VARCHAR(300) NOT NULL,
    phone_number VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_person PRIMARY KEY (id),
    CONSTRAINT uq_person_id_number UNIQUE (id_number),
    CONSTRAINT ck_person_age CHECK (age BETWEEN 18 AND 120),
    CONSTRAINT ck_person_gender CHECK (gender IN ('FEMALE', 'MALE', 'OTHER', 'UNSPECIFIED'))
);

CREATE TABLE customer_data.customer
(
    person_id         UUID         NOT NULL,
    customer_id       UUID         NOT NULL,
    password_hash     VARCHAR(100) NOT NULL,
    status            VARCHAR(20)  NOT NULL,
    aggregate_version BIGINT       NOT NULL,
    CONSTRAINT pk_customer PRIMARY KEY (person_id),
    CONSTRAINT fk_customer_person FOREIGN KEY (person_id) REFERENCES customer_data.person (id),
    CONSTRAINT uq_customer_customer_id UNIQUE (customer_id),
    CONSTRAINT ck_customer_status CHECK (status IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT ck_customer_aggregate_version CHECK (aggregate_version > 0)
);

CREATE TABLE customer_data.outbox_event
(
    event_id          UUID         NOT NULL,
    aggregate_id      UUID         NOT NULL,
    aggregate_version BIGINT       NOT NULL,
    event_type        VARCHAR(100) NOT NULL,
    payload           JSONB        NOT NULL,
    occurred_at       TIMESTAMPTZ  NOT NULL,
    created_at        TIMESTAMPTZ  NOT NULL,
    published_at      TIMESTAMPTZ,
    next_attempt_at   TIMESTAMPTZ  NOT NULL,
    attempt_count     INTEGER      NOT NULL DEFAULT 0,
    last_error        VARCHAR(1000),
    status            VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_outbox_event PRIMARY KEY (event_id),
    CONSTRAINT ck_outbox_attempt_count CHECK (attempt_count >= 0),
    CONSTRAINT ck_outbox_status CHECK (status IN ('PENDING', 'PUBLISHED', 'FAILED'))
);

CREATE INDEX ix_outbox_pending_delivery
    ON customer_data.outbox_event (next_attempt_at, created_at)
    WHERE status = 'PENDING';
