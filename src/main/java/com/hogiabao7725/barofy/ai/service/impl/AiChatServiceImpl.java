package com.hogiabao7725.barofy.ai.service.impl;

import com.hogiabao7725.barofy.ai.constant.AiConstants;
import com.hogiabao7725.barofy.ai.constant.AiPromptConstants;
import com.hogiabao7725.barofy.ai.dto.model.AiRagInternalResult;
import com.hogiabao7725.barofy.ai.dto.request.AiChatRequest;
import com.hogiabao7725.barofy.ai.dto.response.AiChatResponse;
import com.hogiabao7725.barofy.ai.dto.response.AiProductCardResponse;
import com.hogiabao7725.barofy.ai.enums.ProductStockStatus;
import com.hogiabao7725.barofy.ai.service.AiChatService;
import com.hogiabao7725.barofy.entity.Product;
import com.hogiabao7725.barofy.service.ObjectStorageService;
import com.hogiabao7725.barofy.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiChatServiceImpl implements AiChatService {

    private final VectorStore vectorStore;
    private final ProductService productService;
    private final ObjectStorageService objectStorageService;
    private final ChatClient chatClient;

    @Override
    public AiChatResponse chat(AiChatRequest request) {
        // Step 1: Extract and sanitize user query
        String userQuery = request.message().trim();

        // Step 2: Retrieve POLICY docs (type == 'POLICY')
        List<Document> policyDocs = retrievalDocs(
                userQuery,
                AiConstants.METADATA_TYPE_POLICY,
                AiConstants.POLICY_TOP_K,
                AiConstants.POLICY_SIMILARITY_THRESHOLD
        );
        log.debug("Retrieved {} policy documents for query: '{}'", policyDocs.size(), userQuery);

        // Step 3: Retrieve PRODUCT docs (type == 'PRODUCT')
        List<Document> productDocs = retrievalDocs(
                userQuery,
                AiConstants.METADATA_TYPE_PRODUCT,
                AiConstants.PRODUCT_TOP_K,
                AiConstants.PRODUCT_SIMILARITY_THRESHOLD
        );
        log.debug("Retrieved {} product documents for query: '{}'", productDocs.size(), userQuery);

        // Step 4: Live Database Hydration — fetch fresh price & stock
        List<UUID> candidateIds = productDocs.stream()
                .map(doc -> (String) doc.getMetadata().get(AiConstants.METADATA_PRODUCT_ID))
                .map(this::toUuidOrNull)
                .filter(Objects::nonNull)
                .toList();

        Map<UUID, Product> productMap = candidateIds.isEmpty()
                ? new HashMap<>()
                : productService.getEntitiesWithCategoryByIds(candidateIds)
                .stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        // Step 5: Rank candidate products by 3-state inventory matrix
        List<Product> rankedProducts = candidateIds.stream()
                .map(productMap::get)
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingInt(p -> ProductStockStatus.from(p).getPriority()))
                .toList();

        // Step 6: Construct Augmented Context (policy + product)
        String policyContext = policyDocs.isEmpty()
                ? AiPromptConstants.EMPTY_POLICY_CONTEXT
                : policyDocs.stream()
                .map(Document::getText)
                .filter(Objects::nonNull)
                .collect(Collectors.joining("\n\n---\n\n"));

        String productContext = rankedProducts.isEmpty()
                ? AiPromptConstants.EMPTY_PRODUCT_CONTEXT
                : rankedProducts.stream()
                .map(this::formatProductContext)
                .collect(Collectors.joining("\n"));

        // Step 7: Sliding window history (6 messages)
        List<AiChatRequest.ChatMessage> rawHistory = request.history();
        int fromIndex = Math.max(0, rawHistory.size() - AiConstants.MAX_HISTORY_MESSAGES);
        List<Message> historyMessages = rawHistory.subList(fromIndex, rawHistory.size()).stream()
                .map(msg -> switch (msg.role()) {
                    case USER -> (Message) new UserMessage(msg.content().trim());
                    case ASSISTANT -> (Message) new AssistantMessage(msg.content().trim());
                })
                .toList();

        // Step 8: Call Gemini LLM via ChatClient
        String augmentedUserPrompt = String.format(
                AiPromptConstants.RAG_USER_PROMPT_TEMPLATE,
                policyContext,
                productContext,
                userQuery
        );

        AiRagInternalResult result = chatClient.prompt()
                .messages(historyMessages)
                .user(augmentedUserPrompt)
                .call()
                .entity(AiRagInternalResult.class);

        // Step 9: Assemble & return response
        String reply = (result != null && StringUtils.hasText(result.reply()))
                ? result.reply().trim()
                : AiPromptConstants.DEFAULT_FALLBACK_REPLY;

        List<UUID> selectedProductIds = (result == null || result.recommendedProductIds() == null)
                ? List.of()
                : result.recommendedProductIds().stream()
                .map(this::toUuidOrNull)
                .filter(Objects::nonNull)
                .toList();

        // Hydrate missing historical products by current RAG search
        List<UUID> missingIds = selectedProductIds.stream()
                .filter(id -> !productMap.containsKey(id))
                .toList();

        if (!missingIds.isEmpty()) {
            productService.getEntitiesWithCategoryByIds(missingIds)
                    .forEach(p -> productMap.put(p.getId(), p));
        }

        List<AiProductCardResponse> suggestedProducts = selectedProductIds.stream()
                .map(productMap::get)
                .filter(Objects::nonNull)
                .limit(AiConstants.MAX_SUGGESTED_PRODUCTS)
                .map(p -> AiProductCardResponse.from(p, objectStorageService.getPublicUrl(p.getThumbnailKey())))
                .toList();

        return new AiChatResponse(reply, suggestedProducts);
    }

    private List<Document> retrievalDocs(String query, String docType, int topK, double threshold) {
        SearchRequest searchRequest = SearchRequest.builder()
                .query(query)
                .topK(topK)
                .similarityThreshold(threshold)
                .filterExpression(new FilterExpressionBuilder()
                        .eq(AiConstants.METADATA_TYPE, docType)
                        .build())
                .build();
        return vectorStore.similaritySearch(searchRequest);
    }

    private String formatProductContext(Product product) {
        return String.format(
                AiPromptConstants.PRODUCT_CONTEXT_TEMPLATE,
                product.getId(),
                product.getName(),
                product.getCategory() != null ? product.getCategory().getName() : "Không có",
                product.getPrice(),
                product.getStock(),
                ProductStockStatus.from(product).name(),
                product.getAverageRating() != null ? product.getAverageRating() : BigDecimal.ZERO,
                product.getTotalReviews() != null ? product.getTotalReviews() : 0,
                product.getDescription()
        );
    }

    private UUID toUuidOrNull(String idStr) {
        if (!StringUtils.hasText(idStr)) {
            return null;
        }
        try {
            return UUID.fromString(idStr.trim());
        } catch (IllegalArgumentException e) {
            log.warn("Invalid UUID format received: '{}'", idStr);
            return null;
        }
    }
}
