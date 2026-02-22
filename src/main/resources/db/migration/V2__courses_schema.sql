CREATE TABLE courses (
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
