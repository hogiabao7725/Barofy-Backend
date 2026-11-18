package com.hogiabao7725.barofy.ai.listener;

import com.hogiabao7725.barofy.ai.ingestion.ProductVectorIndexer;
import com.hogiabao7725.barofy.event.ProductUpdatedEvent;
import com.hogiabao7725.barofy.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductVectorEventListener {

    private final ProductRepository productRepository;
    private final ProductVectorIndexer productVectorIndexer;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onProductUpdated(ProductUpdatedEvent event) {
        log.info(
                "AI Module received ProductUpdatedEvent: productId={}, action={}",
                event.productId(),
                event.action()
        );

        try {
            if (event.action() == ProductUpdatedEvent.Action.CREATED
                    || event.action() == ProductUpdatedEvent.Action.UPDATED) {
                productRepository.findWithCategoryById(event.productId()).ifPresentOrElse(
                        productVectorIndexer::syncSingleProduct,
                        () -> log.warn("Product not found for vector sync: id={}", event.productId())
                );
            }
        } catch (Exception e) {
            log.error("Failed to sync vector for productId={}: {}", event.productId(), e.getMessage(), e);
        }
    }
}
