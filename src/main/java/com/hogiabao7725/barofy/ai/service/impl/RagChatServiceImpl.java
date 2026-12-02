package com.hogiabao7725.barofy.ai.service.impl;

import com.hogiabao7725.barofy.ai.constant.RagConstants;
import com.hogiabao7725.barofy.ai.constant.RagPromptConstants;
import com.hogiabao7725.barofy.ai.dto.model.RagChatInternalResult;
import com.hogiabao7725.barofy.ai.dto.response.RagChatResponse;
import com.hogiabao7725.barofy.ai.dto.response.RagOrderCardResponse;
import com.hogiabao7725.barofy.ai.dto.response.RagProductCardResponse;
import com.hogiabao7725.barofy.ai.service.RagAssistant;
import com.hogiabao7725.barofy.ai.service.RagChatService;
import com.hogiabao7725.barofy.entity.Order;
import com.hogiabao7725.barofy.entity.Product;
import com.hogiabao7725.barofy.service.ObjectStorageService;
import com.hogiabao7725.barofy.service.OrderService;
import com.hogiabao7725.barofy.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RagChatServiceImpl implements RagChatService {

    private final RagAssistant ragAssistant;
    private final ProductService productService;
    private final ObjectStorageService objectStorageService;
    private final OrderService orderService;

    @Override
    public RagChatResponse chat(String sessionId, UUID currentUserId, String message) {
        try {
            RagChatInternalResult internalResult = ragAssistant.chat(sessionId.trim(), message.trim());

            List<RagProductCardResponse> suggestedProducts = hydrateSuggestedProducts(
                    internalResult.recommendedProductIds()
            );

            List<RagOrderCardResponse> suggestedOrders = hydrateSuggestedOrders(
                    currentUserId,
                    internalResult.recommendedOrderNumbers()
            );

            return new RagChatResponse(internalResult.reply(), suggestedProducts, suggestedOrders);
        } catch (Exception e) {
            log.error("Failed to process AI chat for session '{}': {}", sessionId, e.getMessage(), e);
            return new RagChatResponse(RagPromptConstants.DEFAULT_FALLBACK_REPLY, List.of(), List.of());
        }
    }

    private List<RagOrderCardResponse> hydrateSuggestedOrders(UUID userId, List<String> rawOrderNumbers) {
        if (userId == null || rawOrderNumbers == null || rawOrderNumbers.isEmpty()) {
            return List.of();
        }

        List<String> normalizedNumbers = rawOrderNumbers.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(String::toUpperCase)
                .distinct()
                .limit(RagConstants.MAX_RECOMMENDED_ORDERS)
                .toList();

        if (normalizedNumbers.isEmpty()) {
            return List.of();
        }

        Map<String, Order> ordersByNumber =
                orderService.getEntitiesByOrderNumberInAndUserId(normalizedNumbers, userId)
                        .stream()
                        .collect(Collectors.toMap(
                                order -> order.getOrderNumber().toUpperCase(Locale.ROOT),
                                Function.identity()
                        ));

        return normalizedNumbers.stream()
                .map(ordersByNumber::get)
                .filter(Objects::nonNull)
                .map(order -> RagOrderCardResponse.from(
                        order,
                        objectStorageService.getPublicUrl(order.getFirstItemImage())
                ))
                .toList();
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
