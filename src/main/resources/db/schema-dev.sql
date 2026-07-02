-- Dev schema: hibernate ddl-auto=update tự tạo bảng từ entity
-- File này chỉ chạy thêm nếu cần index hoặc constraint bổ sung

-- Index cho test_apis (Hibernate không tạo index cho @Column, chỉ tạo cho @Table.indexes)
CREATE INDEX IF NOT EXISTS idx_test_apis_email ON test_apis(email);
CREATE INDEX IF NOT EXISTS idx_test_apis_name ON test_apis(name);
CREATE INDEX IF NOT EXISTS idx_test_apis_status ON test_apis(status);
CREATE INDEX IF NOT EXISTS idx_test_apis_gender ON test_apis(gender);
CREATE INDEX IF NOT EXISTS idx_test_apis_deleted ON test_apis(deleted);
CREATE INDEX IF NOT EXISTS idx_test_apis_created_at ON test_apis(created_at);

-- Auth module indexes (Hibernate ddl-auto=update creates tables from entities)
CREATE INDEX IF NOT EXISTS idx_admin_users_email ON admin_users(email);
CREATE INDEX IF NOT EXISTS idx_admin_users_role ON admin_users(role);
CREATE INDEX IF NOT EXISTS idx_admin_users_is_active ON admin_users(is_active);
CREATE INDEX IF NOT EXISTS idx_refresh_tokens_user_id ON refresh_tokens(user_id);
CREATE INDEX IF NOT EXISTS idx_refresh_tokens_expires_at ON refresh_tokens(expires_at);
