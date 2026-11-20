package com.hogiabao7725.barofy.ai.constant;

public final class AiConstants {

    private AiConstants() {

    }

    // === RAG Search Parameters ===
    public static final double POLICY_SIMILARITY_THRESHOLD = 0.55;
    public static final double PRODUCT_SIMILARITY_THRESHOLD = 0.60;
    public static final int POLICY_TOP_K = 4;
    public static final int PRODUCT_TOP_K = 10;
    public static final int MAX_SUGGESTED_PRODUCTS = 4;
    public static final int MAX_HISTORY_MESSAGES = 6;

    // === Ingestion & Batch Processing ===
    public static final String KNOWLEDGE_BASE_PATH = "rag/store-knowledge-base.md";
    public static final String DOC_SOURCE = "store-knowledge-base.md";
    public static final String ID_PREFIX_KB = "kb-chunk-";
    public static final String ID_PREFIX_PRODUCT = "prod-";
    public static final int BATCH_SIZE = 50;
    public static final long BATCH_DELAY_MS = 35_000L;

    // === pgvector Metadata Keys & Values ===
    public static final String METADATA_TYPE = "type";
    public static final String METADATA_TYPE_POLICY = "POLICY";
    public static final String METADATA_TYPE_PRODUCT = "PRODUCT";
    public static final String METADATA_PRODUCT_ID = "productId";
    public static final String METADATA_PRODUCT_NAME = "productName";
    public static final String METADATA_CATEGORY = "category";
    public static final String METADATA_SOURCE = "source";
    public static final String METADATA_CHUNK_INDEX = "chunkIndex";
    public static final String METADATA_TITLE = "title";
}
