-- Combined schema for Testcontainers integration tests.
-- Mirrors the full Flyway migration history (V1 + V2).
-- Flyway is disabled in the test profile; this script initialises the
-- PostgreSQL container with every table the JPA entities expect.

-- V1: core application tables
CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    account_created TIMESTAMP WITH TIME ZONE NOT NULL,
    account_updated TIMESTAMP WITH TIME ZONE NOT NULL,
    email_verified BOOLEAN NOT NULL DEFAULT false,
    verification_token UUID,
    token_expiry TIMESTAMP WITH TIME ZONE
);

CREATE TABLE IF NOT EXISTS health_checks (
    check_id BIGSERIAL PRIMARY KEY,
    check_datetime TIMESTAMP WITH TIME ZONE NOT NULL
);

-- V2: courses table
CREATE TABLE IF NOT EXISTS courses (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    department_code VARCHAR(20) NOT NULL,
    number VARCHAR(10) NOT NULL,
    title VARCHAR(255) NOT NULL,
    credit_hours INTEGER NOT NULL,
    classification VARCHAR(20) NOT NULL,
    description TEXT,
    prerequisites TEXT,
    has_syllabus BOOLEAN NOT NULL DEFAULT FALSE,
    date_created TIMESTAMP WITH TIME ZONE NOT NULL,
    date_updated TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_courses_dept_number UNIQUE (department_code, number)
);

-- V3: syllabus metadata table
CREATE TABLE IF NOT EXISTS syllabus_metadata (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    course_id UUID NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    file_name VARCHAR(255) NOT NULL,
    s3_bucket_name VARCHAR(255) NOT NULL,
    s3_object_key VARCHAR(1024) NOT NULL,
    content_type VARCHAR(255) NOT NULL,
    file_size BIGINT NOT NULL,
    url VARCHAR(2048) NOT NULL,
    date_created TIMESTAMP WITH TIME ZONE NOT NULL,
    date_updated TIMESTAMP WITH TIME ZONE NOT NULL
);
