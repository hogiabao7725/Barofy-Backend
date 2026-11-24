-- ==============================================================================
-- V11: CREATE VECTOR STORE TABLE FOR RAG (Spring AI PgVectorStore)
-- ==============================================================================

CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE IF NOT EXISTS vector_store (
    id          VARCHAR(255) PRIMARY KEY,
    content     TEXT NOT NULL,
    metadata    JSONB NOT NULL,
    embedding   vector(768) NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_vector_store_embedding 
    ON vector_store USING hnsw (embedding vector_cosine_ops);
