package com.hogiabao7725.barofy.ai.ingestion;

import com.hogiabao7725.barofy.entity.Product;
import com.hogiabao7725.barofy.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductVectorIndexer {

    private static final String DOC_TYPE = "PRODUCT";
    private static final int BATCH_SIZE = 50;
    private static final long BATCH_DELAY_MS = 35_000L;
    private static final String ID_PREFIX = "prod-";

    private final ProductRepository productRepository;
    private final VectorStore vectorStore;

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

        // Remove stale vectors to keep re-sync idempotent
        Filter.Expression productFilter = new FilterExpressionBuilder()
                .eq("type", DOC_TYPE)
                .build();
        vectorStore.delete(productFilter);

        List<Document> documents = products.stream()
                .map(this::buildProductDocument)
                .toList();

        // Batch requests (50 items/call)
        int total = documents.size();
        for (int i = 0; i < total; i += BATCH_SIZE) {
            int end = Math.min(i + BATCH_SIZE, total);
            vectorStore.accept(documents.subList(i, end));

            int progress = (int) Math.round(((double) end / total) * 100);
            log.info("Indexed product batch: {} / {} ({}%)", end, total, progress);

            // Delay for Free Limit
            if (end < total) {
                try {
                    log.info("Pacing batch: waiting {}s for Gemini quota window...", BATCH_DELAY_MS / 1000);
                    Thread.sleep(BATCH_DELAY_MS);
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
     * Upserts a single product vector into pgvector on creation or update.
     */
    public void syncSingleProduct(Product product) {
        vectorStore.accept(List.of(buildProductDocument(product)));
        log.info("Synced vector for productId={}", product.getId());
    }

    /**
     * Deletes a product vector from pgvector (used only on hard delete).
     */
    public void deleteProductVector(UUID productId) {
        String docId = ID_PREFIX + productId;
        vectorStore.delete(List.of(docId));
        log.info("Deleted product vector: id={}", docId);
    }

    private Document buildProductDocument(Product product) {
        String content = """
                Product Name: %s
                Category: %s
                Average Rating: %.1f / 5.0
                Description & Specifications:
                %s
                """.formatted(
                product.getName(),
                product.getCategory().getName(),
                product.getAverageRating(),
                product.getDescription()
        ).trim();

        Map<String, Object> metadata = Map.of(
                "type", DOC_TYPE,
                "productId", product.getId().toString(),
                "productName", product.getName(),
                "category", product.getCategory().getName()
        );

        return Document.builder()
                .id(ID_PREFIX + product.getId())
                .text(content)
                .metadata(metadata)
                .build();
    }
}
