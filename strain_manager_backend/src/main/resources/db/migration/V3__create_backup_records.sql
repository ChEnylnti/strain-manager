CREATE TABLE IF NOT EXISTS backup_records (
    id VARCHAR(36) PRIMARY KEY DEFAULT gen_random_uuid()::text,
    file_name VARCHAR(255) NOT NULL,
    file_path TEXT NOT NULL,
    status VARCHAR(20) NOT NULL,
    file_size BIGINT NOT NULL DEFAULT 0,
    created_by VARCHAR(36) REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    finished_at TIMESTAMPTZ,
    message TEXT,
    CONSTRAINT ck_backup_records_status CHECK (status IN ('preparing', 'success', 'failed', 'restoring'))
);

CREATE INDEX IF NOT EXISTS idx_backup_records_status ON backup_records(status);
CREATE INDEX IF NOT EXISTS idx_backup_records_created_at ON backup_records(created_at);
