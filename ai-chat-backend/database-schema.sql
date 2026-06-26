-- AI Chat Backend Database Schema
-- MySQL 8.0+
-- Create this database first, then run these scripts

-- Create database (if not already created by Spring)
-- CREATE DATABASE ai_chat_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- USE ai_chat_db;

-- =====================================================
-- USERS TABLE
-- =====================================================
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(100) NOT NULL UNIQUE COMMENT 'User email address',
    username VARCHAR(100) NOT NULL COMMENT 'Unique username',
    password VARCHAR(255) NOT NULL COMMENT 'Hashed password using BCrypt',
    first_name VARCHAR(255) COMMENT 'User first name',
    last_name VARCHAR(255) COMMENT 'User last name',
    bio VARCHAR(500) COMMENT 'User biography',
    active BOOLEAN DEFAULT TRUE COMMENT 'Account active status',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Account creation timestamp',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Last update timestamp',
    
    UNIQUE KEY uk_email (email),
    UNIQUE KEY uk_username (username),
    INDEX idx_active (active),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='User accounts';

-- =====================================================
-- USER ROLES TABLE (For Role-Based Access Control)
-- =====================================================
CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL,
    role VARCHAR(50) NOT NULL COMMENT 'Role: USER or ADMIN',
    
    PRIMARY KEY (user_id, role),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='User roles for authorization';

-- =====================================================
-- CHAT SESSIONS TABLE
-- =====================================================
CREATE TABLE IF NOT EXISTS chat_sessions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL COMMENT 'Session title',
    description TEXT COMMENT 'Session description',
    message_count INT DEFAULT 0 COMMENT 'Total messages in session',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Session creation timestamp',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Last update timestamp',
    
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_created_at (created_at),
    INDEX idx_updated_at (updated_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Chat session records';

-- =====================================================
-- CHAT MESSAGES TABLE
-- =====================================================
CREATE TABLE IF NOT EXISTS chat_messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    chat_session_id BIGINT NOT NULL,
    role VARCHAR(50) NOT NULL COMMENT 'Message role: USER or AI',
    content LONGTEXT NOT NULL COMMENT 'Message content',
    ai_response LONGTEXT COMMENT 'AI generated response',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Message creation timestamp',
    
    FOREIGN KEY (chat_session_id) REFERENCES chat_sessions(id) ON DELETE CASCADE,
    INDEX idx_session_id (chat_session_id),
    INDEX idx_role (role),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Chat messages and responses';

-- =====================================================
-- DOCUMENTS TABLE
-- =====================================================
CREATE TABLE IF NOT EXISTS documents (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    filename VARCHAR(255) NOT NULL COMMENT 'Original uploaded filename',
    content_type VARCHAR(120) COMMENT 'Uploaded file content type',
    file_size BIGINT NOT NULL COMMENT 'Uploaded file size in bytes',
    extracted_text LONGTEXT COMMENT 'Text extracted from uploaded document',
    status VARCHAR(50) NOT NULL COMMENT 'UPLOADED, INGESTED, or FAILED',
    chunk_count INT NOT NULL DEFAULT 0 COMMENT 'Number of stored chunks',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_documents_user_id (user_id),
    INDEX idx_documents_status (status),
    INDEX idx_documents_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Uploaded RAG documents';

-- =====================================================
-- DOCUMENT CHUNKS TABLE
-- =====================================================
CREATE TABLE IF NOT EXISTS document_chunks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    document_id BIGINT NOT NULL,
    chunk_index INT NOT NULL COMMENT 'Position of chunk in source document',
    content LONGTEXT NOT NULL COMMENT 'Chunk text used for retrieval',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (document_id) REFERENCES documents(id) ON DELETE CASCADE,
    INDEX idx_chunks_document_id (document_id),
    INDEX idx_chunks_chunk_index (chunk_index)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Chunked document content';

-- =====================================================
-- EMBEDDINGS TABLE
-- =====================================================
CREATE TABLE IF NOT EXISTS embeddings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    document_chunk_id BIGINT NOT NULL UNIQUE,
    dimensions INT NOT NULL,
    vector_json LONGTEXT NOT NULL COMMENT 'Embedding vector stored as JSON float array',
    model VARCHAR(120) COMMENT 'Embedding model identifier',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (document_chunk_id) REFERENCES document_chunks(id) ON DELETE CASCADE,
    INDEX idx_embeddings_chunk_id (document_chunk_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Embedding vectors for RAG search';

-- =====================================================
-- SAMPLE DATA (Optional - for testing)
-- =====================================================
-- Insert a test user
-- INSERT INTO users (email, username, password, first_name, last_name, bio, active)
-- VALUES ('admin@example.com', 'admin', '$2a$10$...', 'Admin', 'User', 'System Administrator', TRUE);

-- Insert admin role
-- INSERT INTO user_roles (user_id, role)
-- VALUES (1, 'ADMIN'), (1, 'USER');

-- =====================================================
-- INDEXES FOR OPTIMIZATION
-- =====================================================
-- Already created above in table definitions

-- =====================================================
-- VIEW FOR USER SUMMARY (Optional)
-- =====================================================
CREATE OR REPLACE VIEW v_user_summary AS
SELECT 
    u.id,
    u.email,
    u.username,
    CONCAT(u.first_name, ' ', u.last_name) as full_name,
    COUNT(DISTINCT cs.id) as total_sessions,
    COUNT(DISTINCT cm.id) as total_messages,
    u.active,
    u.created_at,
    u.updated_at
FROM users u
LEFT JOIN chat_sessions cs ON u.id = cs.user_id
LEFT JOIN chat_messages cm ON cs.id = cm.chat_session_id
GROUP BY u.id, u.email, u.username, u.first_name, u.last_name, u.active, u.created_at, u.updated_at;

-- =====================================================
-- VIEW FOR SESSION STATISTICS (Optional)
-- =====================================================
CREATE OR REPLACE VIEW v_session_stats AS
SELECT 
    cs.id,
    cs.user_id,
    cs.title,
    COUNT(cm.id) as total_messages,
    MAX(cm.created_at) as last_message_at,
    cs.created_at,
    cs.updated_at
FROM chat_sessions cs
LEFT JOIN chat_messages cm ON cs.id = cm.chat_session_id
GROUP BY cs.id, cs.user_id, cs.title, cs.created_at, cs.updated_at;

-- =====================================================
-- VERIFICATION QUERIES
-- =====================================================
-- Show all tables
-- SHOW TABLES;

-- Show table structure
-- DESCRIBE users;
-- DESCRIBE user_roles;
-- DESCRIBE chat_sessions;
-- DESCRIBE chat_messages;

-- Check views
-- SELECT * FROM v_user_summary;
-- SELECT * FROM v_session_stats;

-- =====================================================
-- BACKUP & MAINTENANCE
-- =====================================================
-- Backup database
-- mysqldump -u root -p ai_chat_db > backup.sql

-- Restore database
-- mysql -u root -p ai_chat_db < backup.sql

-- Check table sizes
-- SELECT table_name, ROUND(((data_length + index_length) / 1024 / 1024), 2) as size_mb
-- FROM information_schema.tables
-- WHERE table_schema = 'ai_chat_db'
-- ORDER BY (data_length + index_length) DESC;

-- Optimize tables
-- OPTIMIZE TABLE users;
-- OPTIMIZE TABLE user_roles;
-- OPTIMIZE TABLE chat_sessions;
-- OPTIMIZE TABLE chat_messages;

-- =====================================================
-- END OF SCHEMA
-- =====================================================
