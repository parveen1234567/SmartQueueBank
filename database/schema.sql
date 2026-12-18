-- =====================================================================
-- Smart Queue - Real-Time Bank Token & Queue Management System
-- MySQL 8.x schema.   Run:  mysql -u root -p < schema.sql
-- Column names match the Spring Boot / Hibernate default naming strategy.
-- =====================================================================
DROP DATABASE IF EXISTS smart_queue_bank;
CREATE DATABASE smart_queue_bank CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE smart_queue_bank;

-- 1. users: every login account (customer, staff, admin)
CREATE TABLE users (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    phone         VARCHAR(20)  NULL,
    role          VARCHAR(20)  NOT NULL,
    active        BIT(1)       NOT NULL DEFAULT b'1',
    created_at    DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT chk_users_role CHECK (role IN ('CUSTOMER', 'STAFF', 'ADMIN'))
) ENGINE=InnoDB;

-- 2. customers: customer profile (1:1 with users)
CREATE TABLE customers (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    user_id    BIGINT      NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_customers_user UNIQUE (user_id),
    CONSTRAINT fk_customers_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB;

-- 3. bank_branches
CREATE TABLE bank_branches (
    id      BIGINT       NOT NULL AUTO_INCREMENT,
    name    VARCHAR(100) NOT NULL,
    code    VARCHAR(20)  NOT NULL,
    address VARCHAR(255) NULL,
    city    VARCHAR(80)  NULL,
    active  BIT(1)       NOT NULL DEFAULT b'1',
    PRIMARY KEY (id),
    CONSTRAINT uk_branch_code UNIQUE (code)
) ENGINE=InnoDB;

-- 4. bank_services: one queue per service. "code" is the token prefix (CD, CW, ...)
CREATE TABLE bank_services (
    id                  BIGINT       NOT NULL AUTO_INCREMENT,
    name                VARCHAR(80)  NOT NULL,
    code                VARCHAR(4)   NOT NULL,
    description         VARCHAR(255) NULL,
    avg_service_minutes INT          NOT NULL DEFAULT 5,
    active              BIT(1)       NOT NULL DEFAULT b'1',
    PRIMARY KEY (id),
    CONSTRAINT uk_service_code UNIQUE (code),
    CONSTRAINT uk_service_name UNIQUE (name),
    CONSTRAINT chk_service_minutes CHECK (avg_service_minutes BETWEEN 1 AND 120)
) ENGINE=InnoDB;

-- 5. counters: service windows in a branch. service_id NULL = serves every service
CREATE TABLE counters (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    branch_id  BIGINT      NOT NULL,
    name       VARCHAR(50) NOT NULL,
    service_id BIGINT      NULL,
    active     BIT(1)      NOT NULL DEFAULT b'1',
    PRIMARY KEY (id),
    CONSTRAINT uk_counter_branch_name UNIQUE (branch_id, name),
    CONSTRAINT fk_counters_branch  FOREIGN KEY (branch_id)  REFERENCES bank_branches (id),
    CONSTRAINT fk_counters_service FOREIGN KEY (service_id) REFERENCES bank_services (id)
) ENGINE=InnoDB;

-- 6. staff: staff profile; counter_id is the current counter assignment
--    (this replaces a separate staff_counter_assignments table; one staff member per counter).
CREATE TABLE staff (
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    user_id       BIGINT      NOT NULL,
    employee_code VARCHAR(30) NOT NULL,
    branch_id     BIGINT      NOT NULL,
    counter_id    BIGINT      NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_staff_user UNIQUE (user_id),
    CONSTRAINT uk_staff_employee_code UNIQUE (employee_code),
    CONSTRAINT fk_staff_user    FOREIGN KEY (user_id)    REFERENCES users (id),
    CONSTRAINT fk_staff_branch  FOREIGN KEY (branch_id)  REFERENCES bank_branches (id),
    CONSTRAINT fk_staff_counter FOREIGN KEY (counter_id) REFERENCES counters (id)
) ENGINE=InnoDB;

-- 7. token_sequences: atomic per branch/service/day counter. Token generation locks this row
--    (SELECT ... FOR UPDATE) so two requests can never receive the same number.
CREATE TABLE token_sequences (
    id            BIGINT NOT NULL AUTO_INCREMENT,
    branch_id     BIGINT NOT NULL,
    service_id    BIGINT NOT NULL,
    business_date DATE   NOT NULL,
    last_value    INT    NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uk_sequence_scope UNIQUE (branch_id, service_id, business_date),
    CONSTRAINT fk_sequence_branch  FOREIGN KEY (branch_id)  REFERENCES bank_branches (id),
    CONSTRAINT fk_sequence_service FOREIGN KEY (service_id) REFERENCES bank_services (id)
) ENGINE=InnoDB;

-- 8. tokens
CREATE TABLE tokens (
    id               BIGINT      NOT NULL AUTO_INCREMENT,
    token_number     VARCHAR(20) NOT NULL,
    seq              INT         NOT NULL,
    business_date    DATE        NOT NULL,
    branch_id        BIGINT      NOT NULL,
    service_id       BIGINT      NOT NULL,
    customer_id      BIGINT      NOT NULL,
    counter_id       BIGINT      NULL,
    status           VARCHAR(20) NOT NULL DEFAULT 'WAITING',
    approach_notified BIT(1)     NOT NULL DEFAULT b'0',
    created_at       DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    called_at        DATETIME(6) NULL,
    started_at       DATETIME(6) NULL,
    completed_at     DATETIME(6) NULL,
    version          BIGINT      NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_token_seq    UNIQUE (branch_id, service_id, business_date, seq),
    CONSTRAINT uk_token_number UNIQUE (branch_id, service_id, business_date, token_number),
    CONSTRAINT fk_tokens_branch   FOREIGN KEY (branch_id)   REFERENCES bank_branches (id),
    CONSTRAINT fk_tokens_service  FOREIGN KEY (service_id)  REFERENCES bank_services (id),
    CONSTRAINT fk_tokens_customer FOREIGN KEY (customer_id) REFERENCES customers (id),
    CONSTRAINT fk_tokens_counter  FOREIGN KEY (counter_id)  REFERENCES counters (id),
    CONSTRAINT chk_tokens_status CHECK (status IN ('WAITING','CALLED','SERVING','COMPLETED','CANCELLED','SKIPPED'))
) ENGINE=InnoDB;
CREATE INDEX idx_tokens_queue    ON tokens (branch_id, service_id, business_date, status);
CREATE INDEX idx_tokens_customer ON tokens (customer_id);
CREATE INDEX idx_tokens_counter  ON tokens (counter_id, status);

-- 9. queue_history: audit trail, one row per status change
CREATE TABLE queue_history (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    token_id    BIGINT       NOT NULL,
    from_status VARCHAR(20)  NULL,
    to_status   VARCHAR(20)  NOT NULL,
    counter_id  BIGINT       NULL,
    acted_by    BIGINT       NULL,
    note        VARCHAR(255) NULL,
    created_at  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_history_token   FOREIGN KEY (token_id)   REFERENCES tokens (id),
    CONSTRAINT fk_history_counter FOREIGN KEY (counter_id) REFERENCES counters (id),
    CONSTRAINT fk_history_user    FOREIGN KEY (acted_by)   REFERENCES users (id)
) ENGINE=InnoDB;
CREATE INDEX idx_history_token ON queue_history (token_id);

-- 10. notifications: in-app messages (and a flag saying an e-mail was queued)
CREATE TABLE notifications (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    user_id     BIGINT       NOT NULL,
    token_id    BIGINT       NULL,
    type        VARCHAR(30)  NOT NULL,
    message     VARCHAR(500) NOT NULL,
    email_queued BIT(1)      NOT NULL DEFAULT b'0',
    read_flag   BIT(1)       NOT NULL DEFAULT b'0',
    created_at  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_notifications_user  FOREIGN KEY (user_id)  REFERENCES users (id),
    CONSTRAINT fk_notifications_token FOREIGN KEY (token_id) REFERENCES tokens (id)
) ENGINE=InnoDB;
CREATE INDEX idx_notifications_user ON notifications (user_id, created_at);
