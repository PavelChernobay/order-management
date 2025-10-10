CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE IF NOT EXISTS users
(
	id       UUID PRIMARY KEY DEFAULT gen_random_uuid(),
	username VARCHAR(64) UNIQUE NOT NULL,
	password VARCHAR(255)       NOT NULL,
	role     VARCHAR(20)        NOT NULL
);

CREATE TABLE IF NOT EXISTS orders
(
	id          UUID PRIMARY KEY     DEFAULT gen_random_uuid(),
	user_id     UUID        NOT NULL REFERENCES users (id) ON DELETE CASCADE,
	description TEXT        NOT NULL,
	status      VARCHAR(20) NOT NULL,
	created_at  TIMESTAMP   NOT NULL DEFAULT NOW()
);

