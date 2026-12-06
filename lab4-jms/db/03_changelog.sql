-- Практическая работа №4: журнал изменений, который заполняют MDB-слушатели JMS.
CREATE TABLE IF NOT EXISTS change_log (
    id          BIGSERIAL PRIMARY KEY,
    operation   VARCHAR(20)  NOT NULL,
    entity_name VARCHAR(60)  NOT NULL,
    entity_id   BIGINT,
    summary     VARCHAR(500) NOT NULL,
    changed_at  TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_change_log_changed_at ON change_log (changed_at DESC);
CREATE INDEX IF NOT EXISTS idx_change_log_entity ON change_log (entity_name, entity_id);
