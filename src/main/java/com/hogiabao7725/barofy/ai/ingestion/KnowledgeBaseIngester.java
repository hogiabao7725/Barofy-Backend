package com.hogiabao7725.barofy.ai.ingestion;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.filter.MetadataFilterBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeBaseIngester {

    private static final String KNOWLEDGE_BASE_PATH = "rag/store-knowledge-base.md";

    private static final int MAX_SEGMENT_SIZE_CHARS = 800;
    private static final int MAX_OVERLAP_SIZE_CHARS = 100;
    private static final String METADATA_KEY_SOURCE = "source";
    private static final String METADATA_KEY_TYPE = "type";
    private static final String DOC_SOURCE = "store-knowledge-base.md";
    private static final String METADATA_TYPE_KNOWLEDGE = "knowledge";

    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore<TextSegment> embeddingStore;

    public int ingestKnowledgeBase() {
        Resource knowledgeFile = new ClassPathResource(KNOWLEDGE_BASE_PATH);
        String content = readKnowledgeContent(knowledgeFile);

        if (content.isEmpty()) {
            log.warn("Knowledge file '{}' is empty, skipping ingestion.", KNOWLEDGE_BASE_PATH);
            return 0;
        }

        // Remove existing knowledge vectors
        embeddingStore.removeAll(
                MetadataFilterBuilder.metadataKey(METADATA_KEY_TYPE).isEqualTo(METADATA_TYPE_KNOWLEDGE)
        );

        Metadata metadata = Metadata
                .from(METADATA_KEY_TYPE, METADATA_TYPE_KNOWLEDGE)
                .put(METADATA_KEY_SOURCE, DOC_SOURCE);

        DocumentSplitter splitter = DocumentSplitters.recursive(MAX_SEGMENT_SIZE_CHARS, MAX_OVERLAP_SIZE_CHARS);
        List<TextSegment> segments = splitter.split(Document.from(content, metadata));

        if (segments.isEmpty()) {
            log.warn("No segments produced from '{}', skipping embedding.", DOC_SOURCE);
            return 0;
        }

        List<Embedding> embeddings = embeddingModel.embedAll(segments).content();
        embeddingStore.addAll(embeddings, segments);

        log.info("Ingested {} segments from '{}' into vector store.", segments.size(), DOC_SOURCE);
        return segments.size();
    }

    private String readKnowledgeContent(Resource resource) {
        try {
            return resource.getContentAsString(StandardCharsets.UTF_8).trim();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read knowledge file: " + KNOWLEDGE_BASE_PATH, e);
        }
    }
}
