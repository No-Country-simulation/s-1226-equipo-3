-- Startup CRM MVP schema (multi-tenant minimal)
-- IDs: BIGINT identity. Naming: English, snake_case.

CREATE TABLE companies (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    slug VARCHAR(120) NOT NULL,
    timezone VARCHAR(64) NOT NULL DEFAULT 'America/Bogota',
    settings JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_companies_slug UNIQUE (slug)
);

CREATE TABLE users (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    company_id BIGINT NOT NULL REFERENCES companies(id),
    email VARCHAR(150) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'AGENT',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_users_role CHECK (role IN ('ADMIN', 'AGENT'))
);

CREATE UNIQUE INDEX ux_users_email ON users (lower(email));
CREATE INDEX ix_users_company ON users (company_id);

CREATE TABLE funnel_stages (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    company_id BIGINT NOT NULL REFERENCES companies(id),
    name VARCHAR(80) NOT NULL,
    position INTEGER NOT NULL,
    is_won BOOLEAN NOT NULL DEFAULT FALSE,
    is_lost BOOLEAN NOT NULL DEFAULT FALSE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_funnel_stages_company_name UNIQUE (company_id, name),
    CONSTRAINT uq_funnel_stages_company_position UNIQUE (company_id, position),
    CONSTRAINT chk_funnel_stages_position CHECK (position > 0),
    CONSTRAINT chk_funnel_stages_terminal CHECK (NOT (is_won AND is_lost))
);

CREATE INDEX ix_funnel_stages_company ON funnel_stages (company_id);

CREATE TABLE tags (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    company_id BIGINT NOT NULL REFERENCES companies(id),
    name VARCHAR(40) NOT NULL,
    color VARCHAR(20) NOT NULL DEFAULT '#2563EB',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_tags_company_name UNIQUE (company_id, name)
);

CREATE INDEX ix_tags_company ON tags (company_id);

CREATE TABLE contacts (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    company_id BIGINT NOT NULL REFERENCES companies(id),
    type VARCHAR(20) NOT NULL DEFAULT 'LEAD',
    first_name VARCHAR(80) NOT NULL,
    last_name VARCHAR(80),
    email VARCHAR(150),
    phone_e164 VARCHAR(30),
    company VARCHAR(150),
    notes TEXT,
    funnel_stage_id BIGINT NOT NULL REFERENCES funnel_stages(id),
    assigned_to_user_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    source VARCHAR(40),
    last_interaction_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMPTZ,
    CONSTRAINT chk_contacts_type CHECK (type IN ('LEAD', 'CUSTOMER'))
);

CREATE INDEX ix_contacts_company_created ON contacts (company_id, created_at);
CREATE INDEX ix_contacts_company_stage ON contacts (company_id, funnel_stage_id);
CREATE INDEX ix_contacts_company_assigned ON contacts (company_id, assigned_to_user_id);
CREATE UNIQUE INDEX ux_contacts_company_email
    ON contacts (company_id, lower(email))
    WHERE email IS NOT NULL AND deleted_at IS NULL;
CREATE UNIQUE INDEX ux_contacts_company_phone
    ON contacts (company_id, phone_e164)
    WHERE phone_e164 IS NOT NULL AND deleted_at IS NULL;

CREATE TABLE contact_tags (
    contact_id BIGINT NOT NULL REFERENCES contacts(id) ON DELETE CASCADE,
    tag_id BIGINT NOT NULL REFERENCES tags(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    PRIMARY KEY (contact_id, tag_id)
);

CREATE INDEX ix_contact_tags_tag ON contact_tags (tag_id);

CREATE TABLE conversations (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    company_id BIGINT NOT NULL REFERENCES companies(id),
    contact_id BIGINT NOT NULL REFERENCES contacts(id),
    channel VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    assigned_to_user_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    external_thread_id VARCHAR(255),
    last_message_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_conversations_channel CHECK (channel IN ('WHATSAPP', 'EMAIL')),
    CONSTRAINT chk_conversations_status CHECK (status IN ('OPEN', 'CLOSED'))
);

CREATE INDEX ix_conversations_company_last ON conversations (company_id, last_message_at DESC);
CREATE INDEX ix_conversations_contact ON conversations (contact_id);
CREATE UNIQUE INDEX ux_conversations_open_thread
    ON conversations (company_id, contact_id, channel)
    WHERE status = 'OPEN';

CREATE TABLE messages (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    conversation_id BIGINT NOT NULL REFERENCES conversations(id) ON DELETE CASCADE,
    sender_user_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    direction VARCHAR(20) NOT NULL,
    body TEXT NOT NULL,
    provider_message_id VARCHAR(255),
    delivery_status VARCHAR(20) NOT NULL DEFAULT 'QUEUED',
    sent_at TIMESTAMPTZ,
    received_at TIMESTAMPTZ,
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_messages_direction CHECK (direction IN ('INBOUND', 'OUTBOUND')),
    CONSTRAINT chk_messages_delivery_status
        CHECK (delivery_status IN ('QUEUED', 'SENT', 'DELIVERED', 'READ', 'FAILED'))
);

CREATE INDEX ix_messages_conversation_sent ON messages (conversation_id, sent_at);
CREATE UNIQUE INDEX ux_messages_provider_id
    ON messages (provider_message_id)
    WHERE provider_message_id IS NOT NULL;

CREATE TABLE tasks (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    company_id BIGINT NOT NULL REFERENCES companies(id),
    contact_id BIGINT REFERENCES contacts(id) ON DELETE SET NULL,
    assigned_to_user_id BIGINT NOT NULL REFERENCES users(id),
    created_by_user_id BIGINT NOT NULL REFERENCES users(id),
    title VARCHAR(200) NOT NULL,
    description TEXT,
    due_at TIMESTAMPTZ,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    reminder_at TIMESTAMPTZ,
    completed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMPTZ,
    CONSTRAINT chk_tasks_status CHECK (status IN ('PENDING', 'COMPLETED', 'CANCELLED'))
);

CREATE INDEX ix_tasks_company_assigned_status ON tasks (company_id, assigned_to_user_id, status);
CREATE INDEX ix_tasks_company_due ON tasks (company_id, due_at);

CREATE TABLE saved_views (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    company_id BIGINT NOT NULL REFERENCES companies(id),
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name VARCHAR(80) NOT NULL,
    module VARCHAR(20) NOT NULL,
    filters JSONB NOT NULL DEFAULT '{}'::jsonb,
    is_shared BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_saved_views_module CHECK (module IN ('CONTACTS', 'INBOX', 'TASKS')),
    CONSTRAINT uq_saved_views_user_name UNIQUE (company_id, user_id, name)
);

CREATE INDEX ix_saved_views_company_module ON saved_views (company_id, module);
