-- Netflix Clone Backend - PostgreSQL Schema Initialization
-- This script creates isolated schemas for each microservice

-- Create schemas for all services
CREATE SCHEMA IF NOT EXISTS auth_schema;
CREATE SCHEMA IF NOT EXISTS user_schema;
CREATE SCHEMA IF NOT EXISTS video_schema;
CREATE SCHEMA IF NOT EXISTS subscription_schema;
CREATE SCHEMA IF NOT EXISTS analytics_schema;
CREATE SCHEMA IF NOT EXISTS notification_schema;

-- Grant usage on schemas to the postgres user (default user in docker-compose)
GRANT USAGE ON SCHEMA auth_schema TO postgres;
GRANT USAGE ON SCHEMA user_schema TO postgres;
GRANT USAGE ON SCHEMA video_schema TO postgres;
GRANT USAGE ON SCHEMA subscription_schema TO postgres;
GRANT USAGE ON SCHEMA analytics_schema TO postgres;
GRANT USAGE ON SCHEMA notification_schema TO postgres;

-- Grant all privileges on all tables in schemas to postgres user
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA auth_schema TO postgres;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA user_schema TO postgres;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA video_schema TO postgres;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA subscription_schema TO postgres;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA analytics_schema TO postgres;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA notification_schema TO postgres;

-- Grant privileges on future tables
ALTER DEFAULT PRIVILEGES IN SCHEMA auth_schema GRANT ALL PRIVILEGES ON TABLES TO postgres;
ALTER DEFAULT PRIVILEGES IN SCHEMA user_schema GRANT ALL PRIVILEGES ON TABLES TO postgres;
ALTER DEFAULT PRIVILEGES IN SCHEMA video_schema GRANT ALL PRIVILEGES ON TABLES TO postgres;
ALTER DEFAULT PRIVILEGES IN SCHEMA subscription_schema GRANT ALL PRIVILEGES ON TABLES TO postgres;
ALTER DEFAULT PRIVILEGES IN SCHEMA analytics_schema GRANT ALL PRIVILEGES ON TABLES TO postgres;
ALTER DEFAULT PRIVILEGES IN SCHEMA notification_schema GRANT ALL PRIVILEGES ON TABLES TO postgres;

-- Grant sequence privileges for auto-generated IDs
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA auth_schema TO postgres;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA user_schema TO postgres;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA video_schema TO postgres;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA subscription_schema TO postgres;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA analytics_schema TO postgres;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA notification_schema TO postgres;

ALTER DEFAULT PRIVILEGES IN SCHEMA auth_schema GRANT ALL PRIVILEGES ON SEQUENCES TO postgres;
ALTER DEFAULT PRIVILEGES IN SCHEMA user_schema GRANT ALL PRIVILEGES ON SEQUENCES TO postgres;
ALTER DEFAULT PRIVILEGES IN SCHEMA video_schema GRANT ALL PRIVILEGES ON SEQUENCES TO postgres;
ALTER DEFAULT PRIVILEGES IN SCHEMA subscription_schema GRANT ALL PRIVILEGES ON SEQUENCES TO postgres;
ALTER DEFAULT PRIVILEGES IN SCHEMA analytics_schema GRANT ALL PRIVILEGES ON SEQUENCES TO postgres;
ALTER DEFAULT PRIVILEGES IN SCHEMA notification_schema GRANT ALL PRIVILEGES ON SEQUENCES TO postgres;


-- ============================================
-- ADMIN USERS TABLE
-- ============================================
CREATE TABLE IF NOT EXISTS auth_schema.admin_users (
    id VARCHAR(255) PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    permissions JSONB DEFAULT '[]',
    last_login TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    active BOOLEAN DEFAULT true,
    version BIGINT DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_admin_users_email ON auth_schema.admin_users(email);
CREATE INDEX IF NOT EXISTS idx_admin_users_role ON auth_schema.admin_users(role);

-- ============================================
-- CONTENT PRODUCERS TABLE
-- ============================================
CREATE TABLE IF NOT EXISTS auth_schema.content_producers (
    id VARCHAR(255) PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    company_name VARCHAR(255),
    website VARCHAR(255),
    description TEXT,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    verified_at TIMESTAMP,
    verified_by VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    last_active TIMESTAMP,
    version BIGINT DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_content_producers_email ON auth_schema.content_producers(email);
CREATE INDEX IF NOT EXISTS idx_content_producers_status ON auth_schema.content_producers(status);

-- ============================================
-- AUDIT LOGS TABLE
-- ============================================
CREATE TABLE IF NOT EXISTS auth_schema.audit_logs (
    id VARCHAR(255) PRIMARY KEY,
    admin_id VARCHAR(255) NOT NULL,
    action VARCHAR(255) NOT NULL,
    entity_type VARCHAR(50) NOT NULL,
    entity_id VARCHAR(255),
    details JSONB,
    ip_address VARCHAR(50),
    timestamp TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_audit_logs_admin_id ON auth_schema.audit_logs(admin_id);
CREATE INDEX IF NOT EXISTS idx_audit_logs_entity_type ON auth_schema.audit_logs(entity_type);
CREATE INDEX IF NOT EXISTS idx_audit_logs_timestamp ON auth_schema.audit_logs(timestamp);

-- ============================================
-- PRODUCER VIDEO SUBMISSIONS TABLE
-- ============================================
CREATE TABLE IF NOT EXISTS video_schema.producer_video_submissions (
    id VARCHAR(255) PRIMARY KEY,
    producer_id VARCHAR(255) NOT NULL,
    video_id VARCHAR(255),
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING_REVIEW',
    submitted_at TIMESTAMP NOT NULL DEFAULT NOW(),
    reviewed_at TIMESTAMP,
    reviewed_by VARCHAR(255),
    rejection_reason TEXT,
    version BIGINT DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_producer_submissions_producer ON video_schema.producer_video_submissions(producer_id);
CREATE INDEX IF NOT EXISTS idx_producer_submissions_status ON video_schema.producer_video_submissions(status);
