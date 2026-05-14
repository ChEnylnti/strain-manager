CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE users (
    id VARCHAR(36) PRIMARY KEY DEFAULT gen_random_uuid()::text,
    username VARCHAR(64) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    display_name VARCHAR(64) NOT NULL,
    email VARCHAR(128) UNIQUE,
    phone VARCHAR(32),
    status VARCHAR(20) NOT NULL DEFAULT 'active',
    last_login_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ
);

CREATE TABLE roles (
    id VARCHAR(36) PRIMARY KEY DEFAULT gen_random_uuid()::text,
    code VARCHAR(64) NOT NULL UNIQUE,
    name VARCHAR(64) NOT NULL,
    description VARCHAR(255),
    is_system BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE permissions (
    id VARCHAR(36) PRIMARY KEY DEFAULT gen_random_uuid()::text,
    code VARCHAR(80) NOT NULL UNIQUE,
    name VARCHAR(80) NOT NULL,
    module VARCHAR(80) NOT NULL,
    description VARCHAR(255),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE user_roles (
    user_id VARCHAR(36) NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id VARCHAR(36) NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE role_permissions (
    role_id VARCHAR(36) NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    permission_id VARCHAR(36) NOT NULL REFERENCES permissions(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (role_id, permission_id)
);

CREATE TABLE projects (
    id VARCHAR(36) PRIMARY KEY DEFAULT gen_random_uuid()::text,
    name VARCHAR(120) NOT NULL,
    current_stage SMALLINT NOT NULL DEFAULT 1,
    status VARCHAR(20) NOT NULL DEFAULT 'active',
    original_file_path TEXT,
    owner_user_id VARCHAR(36) REFERENCES users(id),
    priority SMALLINT NOT NULL DEFAULT 0,
    remark TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    completed_at TIMESTAMPTZ,
    archived_at TIMESTAMPTZ,
    deleted_at TIMESTAMPTZ,
    CONSTRAINT ck_projects_current_stage CHECK (current_stage BETWEEN 1 AND 7),
    CONSTRAINT ck_projects_status CHECK (status IN ('active', 'completed', 'archived', 'deferred'))
);

CREATE INDEX idx_projects_status ON projects(status);
CREATE INDEX idx_projects_current_stage ON projects(current_stage);
CREATE INDEX idx_projects_updated_at ON projects(updated_at);
CREATE INDEX idx_projects_owner_user_id ON projects(owner_user_id);

CREATE TABLE project_stage_records (
    id VARCHAR(36) PRIMARY KEY DEFAULT gen_random_uuid()::text,
    project_id VARCHAR(36) NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    stage_no SMALLINT NOT NULL,
    method TEXT,
    description TEXT,
    preservation_id VARCHAR(64),
    preservation_date DATE,
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_by VARCHAR(36) REFERENCES users(id),
    updated_by VARCHAR(36) REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uk_project_stage UNIQUE (project_id, stage_no),
    CONSTRAINT ck_stage_records_stage_no CHECK (stage_no BETWEEN 1 AND 7)
);

CREATE INDEX idx_stage_records_project_id ON project_stage_records(project_id);
CREATE INDEX idx_stage_records_stage_no ON project_stage_records(stage_no);
CREATE INDEX idx_stage_records_payload_gin ON project_stage_records USING GIN(payload);

CREATE TABLE attachments (
    id VARCHAR(36) PRIMARY KEY DEFAULT gen_random_uuid()::text,
    project_id VARCHAR(36) NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    stage_no SMALLINT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    original_name VARCHAR(255) NOT NULL,
    file_path TEXT NOT NULL,
    content_type VARCHAR(100),
    file_size BIGINT NOT NULL,
    checksum VARCHAR(128),
    uploaded_by VARCHAR(36) REFERENCES users(id),
    uploaded_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    CONSTRAINT ck_attachments_stage_no CHECK (stage_no BETWEEN 1 AND 7)
);

CREATE INDEX idx_attachments_project_stage ON attachments(project_id, stage_no);
CREATE INDEX idx_attachments_uploaded_at ON attachments(uploaded_at);

CREATE TABLE storage_boxes (
    id VARCHAR(36) PRIMARY KEY DEFAULT gen_random_uuid()::text,
    name VARCHAR(120) NOT NULL UNIQUE,
    type VARCHAR(20) NOT NULL,
    rows_count SMALLINT NOT NULL DEFAULT 9,
    cols_count SMALLINT NOT NULL DEFAULT 9,
    description TEXT,
    sort_order INT NOT NULL DEFAULT 0,
    created_by VARCHAR(36) REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at TIMESTAMPTZ,
    CONSTRAINT ck_storage_boxes_type CHECK (type IN ('ecoli', 'aspergillus', 'other'))
);

CREATE INDEX idx_storage_boxes_type ON storage_boxes(type);
CREATE INDEX idx_storage_boxes_sort_order ON storage_boxes(sort_order);

CREATE TABLE storage_box_wells (
    id VARCHAR(36) PRIMARY KEY DEFAULT gen_random_uuid()::text,
    box_id VARCHAR(36) NOT NULL REFERENCES storage_boxes(id) ON DELETE CASCADE,
    well_code VARCHAR(8) NOT NULL,
    project_id VARCHAR(36) NOT NULL UNIQUE REFERENCES projects(id),
    project_name_snapshot VARCHAR(120) NOT NULL,
    stage_snapshot SMALLINT NOT NULL,
    placed_by VARCHAR(36) REFERENCES users(id),
    placed_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    remark TEXT,
    CONSTRAINT uk_storage_box_well UNIQUE (box_id, well_code),
    CONSTRAINT ck_storage_wells_stage CHECK (stage_snapshot BETWEEN 1 AND 7)
);

CREATE INDEX idx_storage_box_wells_box_id ON storage_box_wells(box_id);
CREATE INDEX idx_storage_box_wells_project_id ON storage_box_wells(project_id);

CREATE TABLE storage_staging_items (
    id VARCHAR(36) PRIMARY KEY DEFAULT gen_random_uuid()::text,
    project_id VARCHAR(36) NOT NULL UNIQUE REFERENCES projects(id),
    project_name_snapshot VARCHAR(120) NOT NULL,
    stage_snapshot SMALLINT NOT NULL,
    note TEXT,
    staged_by VARCHAR(36) REFERENCES users(id),
    staged_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_storage_staging_stage CHECK (stage_snapshot BETWEEN 1 AND 7)
);

CREATE TABLE audit_logs (
    id VARCHAR(36) PRIMARY KEY DEFAULT gen_random_uuid()::text,
    user_id VARCHAR(36) REFERENCES users(id),
    action VARCHAR(80) NOT NULL,
    entity_type VARCHAR(80) NOT NULL,
    entity_id VARCHAR(64) NOT NULL,
    before_data JSONB,
    after_data JSONB,
    ip_address INET,
    user_agent TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_audit_logs_user_id ON audit_logs(user_id);
CREATE INDEX idx_audit_logs_entity_type ON audit_logs(entity_type);
CREATE INDEX idx_audit_logs_created_at ON audit_logs(created_at);

INSERT INTO roles(code, name, description, is_system)
VALUES
    ('ADMIN', '管理员', '拥有系统全部权限', true),
    ('RESEARCHER', '研究员', '可管理项目、阶段、附件和库存', true),
    ('VIEWER', '只读用户', '只能查看项目和库存', true);

INSERT INTO permissions(code, name, module)
VALUES
    ('user:manage', '用户管理', 'user'),
    ('role:manage', '角色权限管理', 'role'),
    ('project:view', '查看项目', 'project'),
    ('project:create', '创建项目', 'project'),
    ('project:update', '更新项目', 'project'),
    ('project:delete', '删除项目', 'project'),
    ('storage:manage', '库存管理', 'storage'),
    ('attachment:manage', '附件管理', 'attachment'),
    ('backup:export', '备份导出', 'backup'),
    ('backup:import', '备份导入', 'backup'),
    ('stats:view', '查看统计', 'stats'),
    ('system:view', '查看系统状态', 'system');

INSERT INTO role_permissions(role_id, permission_id)
SELECT r.id, p.id
FROM roles r
CROSS JOIN permissions p
WHERE r.code = 'ADMIN';

