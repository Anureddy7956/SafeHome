-- ------------------------------------------------------------------
-- SafeHome - MySQL schema (OPTIONAL)
-- The project uses an embedded H2 database by default and creates the
-- tables itself. Use this script only if you switch db.properties to MySQL.
-- Demo data is inserted automatically on first start when "users" is empty.
-- ------------------------------------------------------------------
CREATE DATABASE IF NOT EXISTS safehome;
USE safehome;

CREATE TABLE IF NOT EXISTS users (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(80)  NOT NULL,
    email         VARCHAR(120) NOT NULL UNIQUE,
    phone         VARCHAR(15),
    address       VARCHAR(255),
    password_hash VARCHAR(64)  NOT NULL,
    role          VARCHAR(20)  NOT NULL DEFAULT 'CUSTOMER',
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS technicians (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    name      VARCHAR(80) NOT NULL,
    phone     VARCHAR(15),
    skill     VARCHAR(30) NOT NULL,
    rating    DOUBLE DEFAULT 4.0,
    available BOOLEAN DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS service_requests (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    ref_no         VARCHAR(20) NOT NULL UNIQUE,
    user_id        INT NOT NULL,
    service_type   VARCHAR(30) NOT NULL,
    description    VARCHAR(500),
    address        VARCHAR(255),
    preferred_date DATE,
    time_slot      VARCHAR(30),
    priority       VARCHAR(15) DEFAULT 'NORMAL',
    status         VARCHAR(20) DEFAULT 'PENDING',
    technician_id  INT NULL,
    estimated_cost DOUBLE DEFAULT 0,
    rating         INT NULL,
    feedback       VARCHAR(300),
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (technician_id) REFERENCES technicians(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS devices (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT NOT NULL,
    name        VARCHAR(60) NOT NULL,
    room        VARCHAR(40) NOT NULL,
    device_type VARCHAR(20) NOT NULL,
    is_on       BOOLEAN DEFAULT FALSE,
    level       INT DEFAULT 0,
    updated_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS activity_log (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    user_id    INT NOT NULL,
    message    VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
