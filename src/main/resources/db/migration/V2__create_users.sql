CREATE TABLE users (
                       id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                       username VARCHAR(30) NOT NULL UNIQUE,
                       password_hash VARCHAR(100) NOT NULL,
                       role VARCHAR(20) NOT NULL
);