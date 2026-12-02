package com.hogiabao7725.barofy.ai.config;

import com.hogiabao7725.barofy.ai.constant.RagConstants;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.tool.ToolArgumentsErrorHandler;
import dev.langchain4j.service.tool.ToolExecutionErrorHandler;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.filter.MetadataFilterBuilder;
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class LangChain4jConfig {

    @Bean
    public EmbeddingStore<TextSegment> embeddingStore(DataSource dataSource) {
        return PgVectorEmbeddingStore.datasourceBuilder()
                .datasource(dataSource)
                .table(RagConstants.RAG_EMBEDDINGS_TABLE)
                .dimension(RagConstants.EMBEDDING_DIMENSION)
                .createTable(false)
                .build();
    }

    @Bean
    public ContentRetriever contentRetriever(
            EmbeddingStore<TextSegment> embeddingStore,
            EmbeddingModel embeddingModel
    ) {
        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .maxResults(RagConstants.KNOWLEDGE_MAX_RESULTS)
                .minScore(RagConstants.KNOWLEDGE_MIN_SCORE)
                .filter(MetadataFilterBuilder.metadataKey(RagConstants.METADATA_KEY_TYPE)
                        .isEqualTo(RagConstants.METADATA_TYPE_KNOWLEDGE))
                .build();
    }

    @Bean
    public ChatMemoryProvider chatMemoryProvider() {
        return sessionId -> new GeminiSafeChatMemory(
                MessageWindowChatMemory.builder()
                        .id(sessionId)
                        .maxMessages(RagConstants.CHAT_MEMORY_MAX_MESSAGES)
                        .build()
        );
    }

    @Bean
    public ToolArgumentsErrorHandler toolArgumentsErrorHandler() {
        // Send argument errors back to Gemini so it can retry the tool with valid arguments.
        return ToolArgumentsErrorHandler.sendExceptionMessageToLlm();
    }

    @Bean
    public ToolExecutionErrorHandler toolExecutionErrorHandler() {
        // Only send errors to Gemini if the exception implements ToolErrorVisibleToLlm.
        // Other errors (DB, network...) propagate up and are handled in AiChatServiceImpl.
        return ToolExecutionErrorHandler.failInvocationUnlessVisibleToLlm();
    }

    /**
     * Decorator ensuring conversation history never starts with an orphaned
     * function_call or function_response turn after sliding-window eviction.
     */
    private record GeminiSafeChatMemory(ChatMemory delegate) implements ChatMemory {

        @Override
        public Object id() {
            return delegate.id();
        }

        @Override
        public void add(ChatMessage message) {
            delegate.add(message);
        }

        @Override
        public List<ChatMessage> messages() {
            List<ChatMessage> raw = new ArrayList<>(delegate.messages());
            int startIndex = 0;

            // Keep leading SystemMessage if present
            if (!raw.isEmpty() && raw.getFirst() instanceof SystemMessage) {
                startIndex = 1;
            }

            // Drop orphaned leading non-UserMessage turns caused by window eviction
            while (startIndex < raw.size() && !(raw.get(startIndex) instanceof UserMessage)) {
                raw.remove(startIndex);
            }

            return raw;
        }

        @Override
        public void clear() {
            delegate.clear();
        }
    }
}
