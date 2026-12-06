-- Практическая работа №1 (Jakarta EE). Автосервис.
-- Схема базы данных PostgreSQL (БД autoservice, порт 5433).
-- Запуск: psql -h localhost -p 5433 -U postgres -d autoservice -f 01_schema.sql

DROP TABLE IF EXISTS repair_orders;
DROP TABLE IF EXISTS cars;

CREATE TABLE cars (
    id              BIGSERIAL PRIMARY KEY,
    vin             VARCHAR(17)  NOT NULL UNIQUE,
    brand           VARCHAR(50)  NOT NULL,
    model           VARCHAR(50)  NOT NULL,
    plate           VARCHAR(12)  NOT NULL,
    production_year INTEGER,
    owner_name      VARCHAR(120) NOT NULL
);

CREATE TABLE repair_orders (
    id          BIGSERIAL PRIMARY KEY,
    car_id      BIGINT       NOT NULL REFERENCES cars (id) ON DELETE CASCADE,
    description VARCHAR(500) NOT NULL,
    status      VARCHAR(20)  NOT NULL,
    opened_at   DATE         NOT NULL,
    closed_at   DATE,
    cost        NUMERIC(10, 2),
    CONSTRAINT chk_repair_orders_status
        CHECK (status IN ('NEW', 'IN_PROGRESS', 'DONE', 'CANCELLED'))
);

CREATE INDEX idx_repair_orders_car ON repair_orders (car_id);
CREATE INDEX idx_repair_orders_opened_at ON repair_orders (opened_at DESC);
