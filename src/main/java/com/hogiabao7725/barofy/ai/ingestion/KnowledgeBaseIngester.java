package com.hogiabao7725.barofy.ai.ingestion;

import com.hogiabao7725.barofy.ai.constant.RagConstants;
import dev.langchain4j.data.document.Document;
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

    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore<TextSegment> embeddingStore;

    public int ingestKnowledgeBase() {
        Resource knowledgeFile = new ClassPathResource(RagConstants.KNOWLEDGE_BASE_PATH);
        String content = readKnowledgeContent(knowledgeFile);

        if (content.isEmpty()) {
            log.warn("Knowledge file '{}' is empty, skipping ingestion.", RagConstants.KNOWLEDGE_BASE_PATH);
            return 0;
        }

        // Remove existing knowledge vectors
        embeddingStore.removeAll(
                MetadataFilterBuilder.metadataKey(RagConstants.METADATA_KEY_TYPE)
                        .isEqualTo(RagConstants.METADATA_TYPE_KNOWLEDGE)
        );

        Metadata metadata = Metadata
                .from(RagConstants.METADATA_KEY_TYPE, RagConstants.METADATA_TYPE_KNOWLEDGE)
                .put(RagConstants.METADATA_KEY_SOURCE, RagConstants.KNOWLEDGE_DOC_SOURCE);

        List<TextSegment> segments = DocumentSplitters.recursive(
                RagConstants.MAX_SEGMENT_SIZE_CHARS,
                RagConstants.MAX_OVERLAP_SIZE_CHARS
        ).split(Document.from(content, metadata));

        List<Embedding> embeddings = embeddingModel.embedAll(segments).content();
        embeddingStore.addAll(embeddings, segments);

        log.info("Ingested {} segments from '{}' into vector store.",
                segments.size(), knowledgeFile.getFilename());

        return segments.size();
    }

    private String readKnowledgeContent(Resource resource) {
        try {
            return resource.getContentAsString(StandardCharsets.UTF_8).trim();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read knowledge file: " + RagConstants.KNOWLEDGE_BASE_PATH, e);
        }
    }
}
