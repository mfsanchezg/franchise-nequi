CREATE TABLE IF NOT EXISTS franchises (
    id   VARCHAR(36) PRIMARY KEY DEFAULT gen_random_uuid()::text,
    name VARCHAR(120) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS branches (
    id           VARCHAR(36) PRIMARY KEY DEFAULT gen_random_uuid()::text,
    franchise_id VARCHAR(36) NOT NULL REFERENCES franchises (id),
    name         VARCHAR(120) NOT NULL,
    UNIQUE (franchise_id, name)
);

CREATE TABLE IF NOT EXISTS products (
    id        VARCHAR(36) PRIMARY KEY DEFAULT gen_random_uuid()::text,
    branch_id VARCHAR(36) NOT NULL REFERENCES branches (id),
    name      VARCHAR(120) NOT NULL,
    stock     INTEGER NOT NULL CHECK (stock >= 0),
    UNIQUE (branch_id, name)
);