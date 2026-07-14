-- ============================================================
-- V1__initial_schema.sql
-- Initial database schema for Virtual Try-On application
-- ============================================================

-- Users table
CREATE TABLE users (
    id                  BIGSERIAL PRIMARY KEY,
    google_id           VARCHAR(255) UNIQUE,
    email               VARCHAR(255) UNIQUE NOT NULL,
    name                VARCHAR(255),
    password_hash       VARCHAR(255),
    profile_picture     TEXT,
    profile_drive_id    VARCHAR(255),
    drive_folder_id     VARCHAR(255),
    enabled             BOOLEAN         NOT NULL DEFAULT FALSE,
    created_at          TIMESTAMP       NOT NULL DEFAULT NOW()
);

-- Email verification tokens
CREATE TABLE verification_tokens (
    id          BIGSERIAL PRIMARY KEY,
    token       VARCHAR(255) UNIQUE NOT NULL,
    user_id     BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    expiry_date TIMESTAMP NOT NULL,
    created_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Garment images uploaded by users
CREATE TABLE garments (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    drive_file_id   VARCHAR(255) NOT NULL,
    public_url      TEXT,
    name            VARCHAR(255),
    category        VARCHAR(20) NOT NULL CHECK (category IN ('UPPER_BODY','LOWER_BODY','DRESSES')),
    quality_warning BOOLEAN DEFAULT FALSE,
    uploaded_at     TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Try-on jobs (also serves as result cache)
CREATE TABLE try_on_jobs (
    job_id              VARCHAR(36) PRIMARY KEY,
    user_id             BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    garment_id          BIGINT REFERENCES garments(id) ON DELETE SET NULL,
    person_drive_id     VARCHAR(255),
    result_drive_id     VARCHAR(255),
    result_url          TEXT,
    status              VARCHAR(20) NOT NULL DEFAULT 'PENDING'
                            CHECK (status IN ('PENDING','PROCESSING','COMPLETED','FAILED')),
    error_message       TEXT,
    ai_mode             VARCHAR(20),    -- 'colab' or 'gradio'
    created_at          TIMESTAMP NOT NULL DEFAULT NOW(),
    completed_at        TIMESTAMP,
    UNIQUE (user_id, garment_id)        -- Cache key: same user+garment = reuse result
);

-- Indexes
CREATE INDEX idx_users_email         ON users(email);
CREATE INDEX idx_users_google_id     ON users(google_id);
CREATE INDEX idx_garments_user_id    ON garments(user_id);
CREATE INDEX idx_garments_category   ON garments(category);
CREATE INDEX idx_jobs_user_id        ON try_on_jobs(user_id);
CREATE INDEX idx_jobs_status         ON try_on_jobs(status);
CREATE INDEX idx_verification_token  ON verification_tokens(token);
