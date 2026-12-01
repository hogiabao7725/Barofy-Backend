package com.hogiabao7725.barofy.ai.service.impl;

import com.hogiabao7725.barofy.ai.constant.RagConstants;
import com.hogiabao7725.barofy.ai.constant.RagPromptConstants;
import com.hogiabao7725.barofy.ai.dto.model.RagChatInternalResult;
import com.hogiabao7725.barofy.ai.dto.response.RagChatResponse;
import com.hogiabao7725.barofy.ai.dto.response.RagProductCardResponse;
import com.hogiabao7725.barofy.ai.service.RagAssistant;
import com.hogiabao7725.barofy.ai.service.RagChatService;
import com.hogiabao7725.barofy.entity.Product;
import com.hogiabao7725.barofy.service.ObjectStorageService;
import com.hogiabao7725.barofy.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RagChatServiceImpl implements RagChatService {

    private final RagAssistant ragAssistant;
    private final ProductService productService;
    private final ObjectStorageService objectStorageService;

    @Override
    public RagChatResponse chat(String sessionId, String message) {
        try {
            RagChatInternalResult aiResult = ragAssistant.chat(sessionId.trim(), message.trim());

            List<RagProductCardResponse> suggestedProducts = hydrateSuggestedProducts(
                    aiResult.recommendedProductIds()
            );

            return new RagChatResponse(aiResult.reply(), suggestedProducts);
        } catch (Exception e) {
            log.error("Failed to process AI chat for session '{}': {}", sessionId, e.getMessage(), e);
            return new RagChatResponse(RagPromptConstants.DEFAULT_FALLBACK_REPLY, List.of());
        }
    }

    private List<RagProductCardResponse> hydrateSuggestedProducts(List<String> rawIds) {
        if (rawIds == null || rawIds.isEmpty()) {
            return List.of();
        }

        List<UUID> validUuids = rawIds.stream()
                .map(this::parseUuidSafely)
                .filter(Objects::nonNull)
                .distinct()
                .limit(RagConstants.MAX_RECOMMENDED_PRODUCTS)
                .toList();

        if (validUuids.isEmpty()) {
            return List.of();
        }

        // // Verify products exist (anti-hallucination check)
        Map<UUID, Product> productMap = productService.getEntitiesWithCategoryByIds(validUuids).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        // Preserve exact ranking order chosen by LLM
        return validUuids.stream()
                .map(productMap::get)
                .filter(Objects::nonNull)
                .map(p -> RagProductCardResponse.from(p, objectStorageService.getPublicUrl(p.getThumbnailKey())))
                .toList();
    }

    private UUID parseUuidSafely(String rawId) {
        try {
            return UUID.fromString(rawId.trim());
        } catch (IllegalArgumentException e) {
            log.warn("LLM returned invalid product UUID: '{}'", rawId);
            return null;
        }
    }
}
