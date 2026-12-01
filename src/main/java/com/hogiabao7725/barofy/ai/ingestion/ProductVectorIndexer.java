package com.hogiabao7725.barofy.ai.ingestion;

import com.hogiabao7725.barofy.ai.constant.AiConstants;
import com.hogiabao7725.barofy.entity.Product;
import com.hogiabao7725.barofy.repository.ProductRepository;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.filter.Filter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

import static dev.langchain4j.store.embedding.filter.MetadataFilterBuilder.metadataKey;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductVectorIndexer {

    private static final String METADATA_KEY_TYPE = "type";
    public static final String METADATA_TYPE_PRODUCT = "PRODUCT";

    private final ProductRepository productRepository;
    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore<TextSegment> embeddingStore;

    /**
     * Re-indexes all products (both active and inactive)
     */
    public int syncAllProducts() {
        log.info("Starting full product vector synchronization");

        List<Product> products = productRepository.findAll(
                Specification.unrestricted(),
                Sort.by("id").ascending()
        );

        if (products.isEmpty()) {
            log.warn("No products found to index");
            return 0;
        }

        // Remove stale product vectors
        embeddingStore.removeAll(
                metadataKey(METADATA_KEY_TYPE).isEqualTo(METADATA_TYPE_PRODUCT)
        );

        int total = products.size();
        for (int i = 0; i < total; i += AiConstants.BATCH_SIZE) {
            int end = Math.min(i + AiConstants.BATCH_SIZE, total);
            List<TextSegment> segments = products.subList(i, end).stream()
                    .map(this::buildProductSegment)
                    .toList();

            List<Embedding> embeddings = embeddingModel.embedAll(segments).content();
            embeddingStore.addAll(embeddings, segments);

            int progress = (int) Math.round(((double) end / total) * 100);
            log.info("Indexed product batch: {} / {} ({}%)", end, total, progress);

            // Delay to respect Gemini free-tier rate limits
            if (end < total) {
                try {
                    log.info("Pacing batch: waiting {}s for Gemini quota window...", AiConstants.BATCH_DELAY_MS / 1000);
                    Thread.sleep(AiConstants.BATCH_DELAY_MS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Vector sync interrupted during batch pacing", e);
                }
            }
        }

        log.info("Product vector synchronization completed. Total indexed: {}", total);
        return total;
    }

    /**
     * Replaces a single product vector in pgvector on creation or update.
     */
    public void syncSingleProduct(Product product) {
        Filter existingVectorFilter =
                metadataKey(AiConstants.METADATA_TYPE).isEqualTo(AiConstants.METADATA_TYPE_PRODUCT)
                .and(metadataKey(AiConstants.METADATA_PRODUCT_ID).isEqualTo(product.getId().toString()));
        embeddingStore.removeAll(existingVectorFilter);

        TextSegment segment = buildProductSegment(product);
        Embedding embedding = embeddingModel.embed(segment).content();
        embeddingStore.add(embedding, segment);

        log.info("Synced vector for productId={}", product.getId());
    }

    private TextSegment buildProductSegment(Product product) {
        String content = """
                Tên sản phẩm: %s
                Danh mục: %s
                Đánh giá: %.1f / 5.0 sao
                Mô tả & Thông số:
                %s
                """.formatted(
                product.getName(),
                product.getCategory().getName(),
                product.getAverageRating(),
                product.getDescription()
        ).trim();

        Metadata metadata = Metadata.from(AiConstants.METADATA_TYPE, AiConstants.METADATA_TYPE_PRODUCT)
                .put(AiConstants.METADATA_PRODUCT_ID, product.getId().toString())
                .put(AiConstants.METADATA_PRODUCT_NAME, product.getName())
                .put(AiConstants.METADATA_CATEGORY, product.getCategory().getName());

        return new TextSegment(content, metadata);
    }
}
