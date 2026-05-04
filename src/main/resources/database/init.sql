DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'user_role') THEN
CREATE TYPE user_role AS ENUM ('ADMIN', 'USER');
END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'otp_status') THEN
CREATE TYPE otp_status AS ENUM ('ACTIVE', 'USED', 'EXPIRED');
END IF;
END $$;

CREATE TABLE IF NOT EXISTS users (
    id SERIAL PRIMARY KEY,
    login VARCHAR(50) NOT NULL UNIQUE,
    passwordHash VARCHAR(255) NOT NULL,
    user_role user_role NOT NULL DEFAULT 'USER',
    email VARCHAR(100) NOT NULL,
    phone VARCHAR(11) NOT NULL,
    telegram VARCHAR(100) NOT NULL,
    telegram_chatid VARCHAR(20)
);


CREATE TABLE IF NOT EXISTS otp_code (
    id SERIAL PRIMARY KEY,
    user_id INT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    code VARCHAR(10) NOT NULL,
    operation VARCHAR(50) NOT NULL,
    status otp_status NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL,
    used_at TIMESTAMP
);


CREATE TABLE otp_config
(
    id INTEGER PRIMARY KEY DEFAULT 1,
    code_length INTEGER NOT NULL,
    ttl_seconds INTEGER NOT NULL
);

INSERT INTO otp_config (id, code_length, ttl_seconds)
SELECT 1, 6, 300
WHERE NOT EXISTS (SELECT 1 FROM otp_config WHERE id = 1);
