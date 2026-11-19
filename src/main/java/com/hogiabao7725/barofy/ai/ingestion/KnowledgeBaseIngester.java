package com.hogiabao7725.barofy.ai.ingestion;

import com.hogiabao7725.barofy.ai.constant.AiConstants;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeBaseIngester {

    private final VectorStore vectorStore;

    public int ingestKnowledgeBase() {
        log.info("Starting Knowledge Base ingestion from classpath: {}", AiConstants.KNOWLEDGE_BASE_PATH);

        // Split by headers and rules to keep section context
        MarkdownDocumentReaderConfig config = MarkdownDocumentReaderConfig.builder()
                .withHorizontalRuleCreateDocument(true)
                .withIncludeCodeBlock(false)
                .withIncludeBlockquote(true)
                .withAdditionalMetadata(AiConstants.METADATA_TYPE, AiConstants.METADATA_TYPE_POLICY)
                .withAdditionalMetadata(AiConstants.METADATA_SOURCE, AiConstants.DOC_SOURCE)
                .build();

        MarkdownDocumentReader reader = new MarkdownDocumentReader(
                new ClassPathResource(AiConstants.KNOWLEDGE_BASE_PATH), config
        );

        List<Document> chunks = buildChunks(reader.get());

        // Clear old policy vectors to keep ingestion idempotent
        Filter.Expression policyFilter = new FilterExpressionBuilder()
                .eq(AiConstants.METADATA_TYPE, AiConstants.METADATA_TYPE_POLICY)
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
            metadata.put(AiConstants.METADATA_CHUNK_INDEX, i);

            String title = (String) metadata.get(AiConstants.METADATA_TITLE);
            String text = raw.getText() != null ? raw.getText().trim() : "";
            if (title != null && !title.isBlank()) {
                text = "### " + title.trim() + "\n\n" + text;
            }

            chunks.add(Document.builder()
                    .id(AiConstants.ID_PREFIX_KB + i)
                    .text(text)
                    .metadata(metadata)
                    .build());
        }

        return chunks;
    }
}
