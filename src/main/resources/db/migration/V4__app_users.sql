CREATE TABLE app_users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(30) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'PLANNER', 'VIEWER')),
    CONSTRAINT uk_app_users_username UNIQUE (username)
);
