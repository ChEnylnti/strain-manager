INSERT INTO users (id, username, password_hash, display_name, status)
VALUES
    ('dev-admin', 'admin', 'dev-only', '开发管理员', 'active')
ON CONFLICT (id) DO NOTHING;

INSERT INTO user_roles (user_id, role_id)
SELECT 'dev-admin', id
FROM roles
WHERE code = 'ADMIN'
ON CONFLICT DO NOTHING;
