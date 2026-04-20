-- V1__Initial_Schema.sql

-- Create permissions table
CREATE TABLE permissions (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_by VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by VARCHAR(255),
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create roles table
CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_by VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by VARCHAR(255),
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create users table
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    account_non_expired BOOLEAN NOT NULL DEFAULT TRUE,
    account_non_locked BOOLEAN NOT NULL DEFAULT TRUE,
    credentials_non_expired BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by VARCHAR(255),
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create user_roles junction table
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

-- Create role_permissions junction table
CREATE TABLE role_permissions (
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE
);

-- Create indexes
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_roles_name ON roles(name);
CREATE INDEX idx_permissions_name ON permissions(name);

-- Insert default permissions
INSERT INTO permissions (name, description, created_by) VALUES
('USER_READ', 'Read user information', 'system'),
('USER_CREATE', 'Create new users', 'system'),
('USER_UPDATE', 'Update user information', 'system'),
('USER_DELETE', 'Delete users', 'system'),
('ROLE_READ', 'Read role information', 'system'),
('ROLE_CREATE', 'Create new roles', 'system'),
('ROLE_UPDATE', 'Update role information', 'system'),
('ROLE_DELETE', 'Delete roles', 'system'),
('PERMISSION_READ', 'Read permission information', 'system'),
('PERMISSION_CREATE', 'Create new permissions', 'system'),
('PERMISSION_UPDATE', 'Update permission information', 'system'),
('PERMISSION_DELETE', 'Delete permissions', 'system'),
('APPROVAL_READ', 'Read approval requests', 'system'),
('APPROVAL_APPROVE', 'Approve requests', 'system'),
('APPROVAL_REJECT', 'Reject requests', 'system'),
('AUDIT_READ', 'Read audit logs', 'system');

-- Insert default roles
INSERT INTO roles (name, description, created_by) VALUES
('ROLE_ADMIN', 'Administrator with full access', 'system'),
('ROLE_USER', 'Regular user', 'system'),
('ROLE_MAKER', 'Maker role for initiating requests', 'system'),
('ROLE_CHECKER', 'Checker role for approving requests', 'system');

-- Assign permissions to roles
INSERT INTO role_permissions (role_id, permission_id) VALUES
-- Admin permissions
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10), (1, 11), (1, 12), (1, 13), (1, 14), (1, 15), (1, 16),
-- User permissions (read-only)
(2, 1), (2, 5), (2, 9), (2, 13), (2, 16),
-- Maker permissions
(3, 1), (3, 2), (3, 3), (3, 5), (3, 6), (3, 7), (3, 9), (3, 10), (3, 11), (3, 13),
-- Checker permissions
(4, 1), (4, 5), (4, 9), (4, 13), (4, 14), (4, 15), (4, 16);

-- Insert default admin user (password: admin123)
INSERT INTO users (username, email, password, enabled, account_non_expired, account_non_locked, credentials_non_expired, created_by) VALUES
('admin', 'admin@company.com', '$2a$10$G5w/cIPZ0gi.URNNGHQ1X.wOO5arzuPW0JOz.JRoIWsJBRIzla.5m', true, true, true, true, 'system');

-- Assign admin role to admin user (using subqueries to avoid hardcoded IDs)
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.username = 'admin' AND r.name = 'ROLE_ADMIN';