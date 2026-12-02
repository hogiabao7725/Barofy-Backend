package com.hogiabao7725.barofy.ai.tool;

import com.hogiabao7725.barofy.ai.constant.RagConstants;
import com.hogiabao7725.barofy.ai.constant.RagPromptConstants;
import com.hogiabao7725.barofy.ai.enums.ProductStockStatus;
import com.hogiabao7725.barofy.entity.Product;
import com.hogiabao7725.barofy.service.ProductService;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.filter.MetadataFilterBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Component(ProductTools.BEAN_NAME)
@RequiredArgsConstructor
@Slf4j
public class ProductTools {

    public static final String BEAN_NAME = "productTools";

    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore<TextSegment> embeddingStore;
    private final ProductService productService;

    @Tool("Search store products by keywords, brand, category, or features to retrieve real-time prices, stock status, and product IDs.")
    public String searchProducts(
        @P("Clean search keywords extracted from user request, e.g., 'Apple MacBook', 'iPhone', 'wireless mouse'")
        String query
    ) {
        log.debug("Executing ProductTools.searchProducts with query='{}'", query);

        // 1. Semantic search with 10 candidates
        Embedding queryEmbedding = embeddingModel.embed(query).content();
        EmbeddingSearchRequest searchRequest = EmbeddingSearchRequest.builder()
                .queryEmbedding(queryEmbedding)
                .maxResults(RagConstants.PRODUCT_MAX_RESULTS)
                .minScore(RagConstants.PRODUCT_MIN_SCORE)
                .filter(MetadataFilterBuilder.metadataKey(RagConstants.METADATA_KEY_TYPE)
                        .isEqualTo(RagConstants.METADATA_TYPE_PRODUCT))
                .build();

        List<UUID> candidateIds = embeddingStore.search(searchRequest).matches().stream()
                .map(match -> match.embedded().metadata().getString(RagConstants.METADATA_KEY_PRODUCT_ID))
                .filter(Objects::nonNull)
                .map(this::parseUuidSafely)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (candidateIds.isEmpty()) {
            return "No matching products found in the catalog.";
        }

        // 2. Fetch real-time state
        List<Product> sortedProducts = productService.getEntitiesWithCategoryByIds(candidateIds).stream()
                .sorted(Comparator.comparingInt((Product p) -> ProductStockStatus.from(p).getPriority()))
                .toList();

        if (sortedProducts.isEmpty()) {
            return "No products available for this query.";
        }

        // 3. Format clean product context for LLM
        String result = sortedProducts.stream()
                .map(this::formatProductItem)
                .collect(Collectors.joining("\n"));

        log.debug("ProductTools.searchProducts returned {} items:\n{}", sortedProducts.size(), result);
        return result;
    }

    private String formatProductItem(Product product) {
        return String.format(
                RagPromptConstants.PRODUCT_TOOL_ITEM_TEMPLATE,
                product.getId(),
                product.getName(),
                product.getCategory().getName(),
                product.getPrice(),
                ProductStockStatus.from(product),
                product.getStock(),
                product.getAverageRating(),
                product.getTotalReviews(),
                product.getDescription()
        ).trim();
    }

    private UUID parseUuidSafely(String rawId) {
        try {
            return UUID.fromString(rawId.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

}
