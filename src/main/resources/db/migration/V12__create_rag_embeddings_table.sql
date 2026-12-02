-- ==============================================================================
-- V12: CREATE RAG EMBEDDINGS TABLE FOR RAG (Langchain4j Vector Store)
-- =============================================================================

CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE IF NOT EXISTS rag_embeddings (
    embedding_id UUID PRIMARY KEY,
    embedding    vector(768),
    text         TEXT,
    metadata     JSONB
);

CREATE INDEX IF NOT EXISTS idx_rag_embeddings_embedding
    ON rag_embeddings USING hnsw (embedding vector_cosine_ops);