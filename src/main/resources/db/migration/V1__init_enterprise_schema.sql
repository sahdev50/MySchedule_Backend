-- Enable UUID extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 1. Identity Context
CREATE TABLE roles (
                       id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
                       name VARCHAR(50) NOT NULL UNIQUE,
                       description VARCHAR(255),
                       created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                       updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                       version BIGINT NOT NULL DEFAULT 0,
                       is_deleted BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE users (
                       id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
                       email VARCHAR(255) NOT NULL UNIQUE,
                       password_hash VARCHAR(255) NOT NULL,
                       first_name VARCHAR(100) NOT NULL,
                       last_name VARCHAR(100) NOT NULL,
                       is_active BOOLEAN NOT NULL DEFAULT TRUE,
                       is_mfa_enabled BOOLEAN NOT NULL DEFAULT FALSE,
                       mfa_secret VARCHAR(64),
                       created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                       updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                       created_by VARCHAR(255) NOT NULL DEFAULT 'SYSTEM',
                       updated_by VARCHAR(255) NOT NULL DEFAULT 'SYSTEM',
                       version BIGINT NOT NULL DEFAULT 0,
                       is_deleted BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_users_email_active ON users(email) WHERE is_deleted = FALSE;

CREATE TABLE user_roles (
                            user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                            role_id UUID NOT NULL REFERENCES roles(id) ON DELETE RESTRICT,
                            PRIMARY KEY (user_id, role_id)
);

CREATE TABLE refresh_tokens (
                                id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
                                user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                token_hash VARCHAR(64) NOT NULL UNIQUE,
                                expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
                                is_revoked BOOLEAN NOT NULL DEFAULT FALSE,
                                created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_refresh_tokens_hash ON refresh_tokens(token_hash) WHERE is_revoked = FALSE;

-- 2. Organization & Workforce Context
CREATE TABLE stores (
                        id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
                        name VARCHAR(150) NOT NULL,
                        code VARCHAR(50) NOT NULL UNIQUE,
                        timezone VARCHAR(50) NOT NULL DEFAULT 'UTC',
                        created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                        updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                        version BIGINT NOT NULL DEFAULT 0,
                        is_deleted BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE departments (
                             id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
                             store_id UUID NOT NULL REFERENCES stores(id),
                             name VARCHAR(100) NOT NULL,
                             created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                             updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                             version BIGINT NOT NULL DEFAULT 0,
                             is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
                             UNIQUE(store_id, name)
);

CREATE TABLE skills (
                        id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
                        name VARCHAR(100) NOT NULL UNIQUE,
                        created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                        updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                        version BIGINT NOT NULL DEFAULT 0,
                        is_deleted BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE employees (
                           id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
                           user_id UUID NOT NULL UNIQUE REFERENCES users(id),
                           store_id UUID NOT NULL REFERENCES stores(id),
                           department_id UUID REFERENCES departments(id),
                           employment_type VARCHAR(30) NOT NULL, -- FULL_TIME, PART_TIME, CONTRACT
                           hourly_rate NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
                           max_weekly_hours INT NOT NULL DEFAULT 40,
                           vacation_balance_days NUMERIC(5, 2) NOT NULL DEFAULT 0.00,
                           created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                           updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                           created_by VARCHAR(255) NOT NULL DEFAULT 'SYSTEM',
                           updated_by VARCHAR(255) NOT NULL DEFAULT 'SYSTEM',
                           version BIGINT NOT NULL DEFAULT 0,
                           is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
                           CONSTRAINT chk_hourly_rate_non_negative CHECK (hourly_rate >= 0),
                           CONSTRAINT chk_max_hours_valid CHECK (max_weekly_hours BETWEEN 1 AND 168)
);

CREATE INDEX idx_employees_store ON employees(store_id) WHERE is_deleted = FALSE;

CREATE TABLE employee_skills (
                                 employee_id UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
                                 skill_id UUID NOT NULL REFERENCES skills(id) ON DELETE RESTRICT,
                                 PRIMARY KEY (employee_id, skill_id)
);

-- 3. Scheduling Context
CREATE TABLE schedules (
                           id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
                           store_id UUID NOT NULL REFERENCES stores(id),
                           start_date DATE NOT NULL,
                           end_date DATE NOT NULL,
                           status VARCHAR(30) NOT NULL, -- DRAFT, PUBLISHED, LOCKED
                           created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                           updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                           created_by VARCHAR(255) NOT NULL DEFAULT 'SYSTEM',
                           updated_by VARCHAR(255) NOT NULL DEFAULT 'SYSTEM',
                           version BIGINT NOT NULL DEFAULT 0,
                           is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
                           CONSTRAINT chk_schedule_dates CHECK (start_date < end_date),
                           CONSTRAINT uk_store_schedule_span UNIQUE(store_id, start_date, end_date)
);

CREATE INDEX idx_schedules_store_status ON schedules(store_id, status) WHERE is_deleted = FALSE;

CREATE TABLE shifts (
                        id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
                        schedule_id UUID NOT NULL REFERENCES schedules(id) ON DELETE CASCADE,
                        employee_id UUID REFERENCES employees(id), -- Nullable for Open Shifts
                        start_time TIMESTAMP WITH TIME ZONE NOT NULL,
                        end_time TIMESTAMP WITH TIME ZONE NOT NULL,
                        shift_type VARCHAR(30) NOT NULL, -- MORNING, AFTERNOON, EVENING, NIGHT
                        status VARCHAR(30) NOT NULL, -- SCHEDULED, COMPLETED, CANCELLED
                        notes TEXT,
                        color VARCHAR(7) DEFAULT '#3182CE',
                        created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                        updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                        created_by VARCHAR(255) NOT NULL DEFAULT 'SYSTEM',
                        updated_by VARCHAR(255) NOT NULL DEFAULT 'SYSTEM',
                        version BIGINT NOT NULL DEFAULT 0,
                        is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
                        CONSTRAINT chk_shift_time_order CHECK (start_time < end_time)
);

-- Prevent overlapping shifts for the same employee using a GiST index and range types
CREATE EXTENSION IF NOT EXISTS btree_gist;
ALTER TABLE shifts ADD CONSTRAINT exclude_overlapping_shifts
    EXCLUDE USING gist (
        employee_id WITH =,
        tstzrange(start_time, end_time) WITH &&
    ) WHERE (employee_id IS NOT NULL AND is_deleted = FALSE);

CREATE INDEX idx_shifts_schedule ON shifts(schedule_id) WHERE is_deleted = FALSE;
CREATE INDEX idx_shifts_employee_time ON shifts(employee_id, start_time, end_time) WHERE is_deleted = FALSE;

-- 4. Commerce & Traffic Context
CREATE TABLE sales_records (
                               id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
                               store_id UUID NOT NULL REFERENCES stores(id),
                               department_id UUID REFERENCES departments(id),
                               recorded_at TIMESTAMP WITH TIME ZONE NOT NULL,
                               actual_amount NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
                               forecast_amount NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
                               created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                               updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                               version BIGINT NOT NULL DEFAULT 0,
                               is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
                               CONSTRAINT chk_sales_non_negative CHECK (actual_amount >= 0 AND forecast_amount >= 0)
);

CREATE INDEX idx_sales_store_time ON sales_records(store_id, recorded_at) WHERE is_deleted = FALSE;

CREATE TABLE guest_counts (
                              id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
                              store_id UUID NOT NULL REFERENCES stores(id),
                              recorded_at TIMESTAMP WITH TIME ZONE NOT NULL,
                              actual_count INT NOT NULL DEFAULT 0,
                              forecast_count INT NOT NULL DEFAULT 0,
                              created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                              updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                              version BIGINT NOT NULL DEFAULT 0,
                              is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
                              CONSTRAINT chk_guests_non_negative CHECK (actual_count >= 0 AND forecast_count >= 0)
);

CREATE INDEX idx_guests_store_time ON guest_counts(store_id, recorded_at) WHERE is_deleted = FALSE;

-- 5. Auditing Context (Append-Only)
CREATE TABLE audit_logs (
                            id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
                            entity_name VARCHAR(100) NOT NULL,
                            entity_id VARCHAR(64) NOT NULL,
                            action VARCHAR(30) NOT NULL, -- CREATED, UPDATED, DELETED, PUBLISHED
                            actor_id VARCHAR(64) NOT NULL,
                            timestamp TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                            old_state JSONB,
                            new_state JSONB
);

CREATE INDEX idx_audit_entity ON audit_logs(entity_name, entity_id);