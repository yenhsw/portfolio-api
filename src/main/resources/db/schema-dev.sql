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

-- Hero module indexes
CREATE INDEX IF NOT EXISTS idx_hero_section_configs_type ON hero_section_configs(section_type);
CREATE INDEX IF NOT EXISTS idx_hero_avatars_type ON hero_avatars(section_type);
CREATE INDEX IF NOT EXISTS idx_hero_buttons_type ON hero_buttons(section_type);
CREATE INDEX IF NOT EXISTS idx_hero_typing_lines_type ON hero_typing_lines(section_type);
CREATE INDEX IF NOT EXISTS idx_hero_typing_lines_sort ON hero_typing_lines(section_type, sort_order);
CREATE INDEX IF NOT EXISTS idx_hero_social_links_type ON hero_social_links(section_type);
CREATE INDEX IF NOT EXISTS idx_hero_social_links_sort ON hero_social_links(section_type, sort_order);

-- Educational module indexes
CREATE INDEX IF NOT EXISTS idx_educational_section_configs_type ON educational_section_configs(section_type);
CREATE INDEX IF NOT EXISTS idx_educational_highlights_type ON educational_highlights(section_type);
CREATE INDEX IF NOT EXISTS idx_educational_highlights_sort ON educational_highlights(section_type, sort_order);
CREATE INDEX IF NOT EXISTS idx_educational_timeline_type ON educational_timeline(section_type);
CREATE INDEX IF NOT EXISTS idx_educational_timeline_sort ON educational_timeline(section_type, sort_order);
CREATE INDEX IF NOT EXISTS idx_educational_certificates_type ON educational_certificates(section_type);
CREATE INDEX IF NOT EXISTS idx_educational_certificates_sort ON educational_certificates(section_type, sort_order);
CREATE INDEX IF NOT EXISTS idx_educational_future_goals_type ON educational_future_goals(section_type);
CREATE INDEX IF NOT EXISTS idx_educational_future_goals_sort ON educational_future_goals(section_type, sort_order);

-- Experience module indexes
CREATE INDEX IF NOT EXISTS idx_experience_section_configs_type ON experience_section_configs(section_type);
CREATE INDEX IF NOT EXISTS idx_experience_work_items_type ON experience_work_items(section_type);
CREATE INDEX IF NOT EXISTS idx_experience_work_items_sort ON experience_work_items(section_type, sort_order);

-- Skills module indexes
CREATE INDEX IF NOT EXISTS idx_skills_section_configs_type ON skills_section_configs(section_type);
CREATE INDEX IF NOT EXISTS idx_skills_statistics_type ON skills_statistics(section_type);
CREATE INDEX IF NOT EXISTS idx_skills_statistics_sort ON skills_statistics(section_type, sort_order);
CREATE INDEX IF NOT EXISTS idx_skills_categories_type ON skills_categories(section_type);
CREATE INDEX IF NOT EXISTS idx_skills_categories_sort ON skills_categories(section_type, sort_order);
CREATE INDEX IF NOT EXISTS idx_skills_items_type ON skills_items(section_type);
CREATE INDEX IF NOT EXISTS idx_skills_items_category ON skills_items(category_id);
CREATE INDEX IF NOT EXISTS idx_skills_items_sort ON skills_items(section_type, sort_order);

-- Projects module indexes
CREATE INDEX IF NOT EXISTS idx_projects_section_configs_type ON projects_section_configs(section_type);
CREATE INDEX IF NOT EXISTS idx_projects_filters_type ON projects_filters(section_type);
CREATE INDEX IF NOT EXISTS idx_projects_filters_sort ON projects_filters(section_type, sort_order);
CREATE INDEX IF NOT EXISTS idx_projects_items_type ON projects_items(section_type);
CREATE INDEX IF NOT EXISTS idx_projects_items_sort ON projects_items(section_type, sort_order);

-- Contact module indexes
CREATE INDEX IF NOT EXISTS idx_contact_section_configs_type ON contact_section_configs(section_type);
CREATE INDEX IF NOT EXISTS idx_contact_info_items_type ON contact_info_items(section_type);
CREATE INDEX IF NOT EXISTS idx_contact_info_items_sort ON contact_info_items(section_type, sort_order);
CREATE INDEX IF NOT EXISTS idx_contact_social_items_type ON contact_social_items(section_type);
CREATE INDEX IF NOT EXISTS idx_contact_social_items_sort ON contact_social_items(section_type, sort_order);
CREATE INDEX IF NOT EXISTS idx_contact_map_configs_type ON contact_map_configs(section_type);
CREATE INDEX IF NOT EXISTS idx_contact_cta_configs_type ON contact_cta_configs(section_type);
CREATE INDEX IF NOT EXISTS idx_contact_form_settings_type ON contact_form_settings(section_type);
CREATE INDEX IF NOT EXISTS idx_contact_mail_receive_configs_type ON contact_mail_receive_configs(section_type);

-- contact_messages.section_type: migrate existing rows before NOT NULL constraint
ALTER TABLE contact_messages ADD COLUMN IF NOT EXISTS section_type INTEGER;
UPDATE contact_messages SET section_type = 1 WHERE section_type IS NULL;
ALTER TABLE contact_messages ALTER COLUMN section_type SET DEFAULT 1;
ALTER TABLE contact_messages ALTER COLUMN section_type SET NOT NULL;

CREATE INDEX IF NOT EXISTS idx_contact_messages_folder ON contact_messages(folder);
CREATE INDEX IF NOT EXISTS idx_contact_messages_created_at ON contact_messages(created_at);
CREATE INDEX IF NOT EXISTS idx_contact_messages_section_type ON contact_messages(section_type);
