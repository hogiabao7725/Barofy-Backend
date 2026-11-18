package com.hogiabao7725.barofy.ai.ingestion;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeBaseIngester {

    private static final String KNOWLEDGE_BASE_PATH = "rag/store-knowledge-base.md";
    private static final String DOC_TYPE = "POLICY";
    private static final String DOC_SOURCE = "store-knowledge-base.md";
    private static final String ID_PREFIX = "kb-chunk-";

    private final VectorStore vectorStore;

    public int ingestKnowledgeBase() {
        log.info("Starting Knowledge Base ingestion from classpath: {}", KNOWLEDGE_BASE_PATH);

        // Split by headers and rules to keep section context
        MarkdownDocumentReaderConfig config = MarkdownDocumentReaderConfig.builder()
                .withHorizontalRuleCreateDocument(true)
                .withIncludeCodeBlock(false)
                .withIncludeBlockquote(true)
                .withAdditionalMetadata("type", DOC_TYPE)
                .withAdditionalMetadata("source", DOC_SOURCE)
                .build();

        MarkdownDocumentReader reader = new MarkdownDocumentReader(
                new ClassPathResource(KNOWLEDGE_BASE_PATH), config
        );

        List<Document> chunks = buildChunks(reader.get());

        // Clear old policy vectors to keep ingestion idempotent
        Filter.Expression policyFilter = new FilterExpressionBuilder()
                .eq("type", DOC_TYPE)
                .build();
        vectorStore.delete(policyFilter);

        // Embeds via Gemini and stores vectors in pgvector
        vectorStore.accept(chunks);
        log.info("Successfully ingested {} policy chunks into Vector Store", chunks.size());

        return chunks.size();
    }

    private List<Document> buildChunks(List<Document> rawChunks) {
        List<Document> chunks = new ArrayList<>(rawChunks.size());

        for (int i = 0; i < rawChunks.size(); i++) {
            Document raw = rawChunks.get(i);
            Map<String, Object> metadata = new HashMap<>(raw.getMetadata());
            metadata.put("chunkIndex", i);

            String title = (String) metadata.get("title");
            String text = raw.getText() != null ? raw.getText().trim() : "";
            if (title != null && !title.isBlank()) {
                text = "### " + title.trim() + "\n\n" + text;
            }

            chunks.add(Document.builder()
                    .id(ID_PREFIX + i)
                    .text(text)
                    .metadata(metadata)
                    .build());
        }

        return chunks;
    }
}
