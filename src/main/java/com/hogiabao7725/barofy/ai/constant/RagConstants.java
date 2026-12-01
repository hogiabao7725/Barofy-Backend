package com.hogiabao7725.barofy.ai.constant;

public final class RagConstants {

    private RagConstants() {
    }

    // ===== Vector Store & Retriever =====
    public static final String RAG_EMBEDDINGS_TABLE = "rag_embeddings";
    public static final int EMBEDDING_DIMENSION = 768;
    public static final int RETRIEVER_MAX_RESULTS = 5;
    public static final double RETRIEVER_MIN_SCORE = 0.6;
    public static final int CHAT_MEMORY_MAX_MESSAGES = 6;

    // ===== Knowledge Base Ingestion =====
    public static final String KNOWLEDGE_BASE_PATH = "rag/store-knowledge-base.md";
    public static final String KNOWLEDGE_DOC_SOURCE = "store-knowledge-base.md";
    public static final int MAX_SEGMENT_SIZE_CHARS = 800;
    public static final int MAX_OVERLAP_SIZE_CHARS = 100;

    // ===== Product Vector Indexing =====
    public static final int PRODUCT_BATCH_SIZE = 50;
    public static final long PRODUCT_BATCH_DELAY_MS = 2000L;

    // ===== Metadata Keys & Types =====
    public static final String METADATA_KEY_TYPE = "type";
    public static final String METADATA_TYPE_KNOWLEDGE = "knowledge";
    public static final String METADATA_TYPE_PRODUCT = "product";
    public static final String METADATA_KEY_SOURCE = "source";
    public static final String METADATA_KEY_PRODUCT_ID = "product_id";
    public static final String METADATA_KEY_PRODUCT_NAME = "product_name";
    public static final String METADATA_KEY_CATEGORY = "category";
}
