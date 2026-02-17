CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    account_created TIMESTAMP WITH TIME ZONE NOT NULL,
    account_updated TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE health_checks (
    check_id BIGSERIAL PRIMARY KEY,
    check_datetime TIMESTAMP WITH TIME ZONE NOT NULL
);