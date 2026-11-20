package com.hogiabao7725.barofy.ai.service.impl;

import com.hogiabao7725.barofy.ai.constant.AiConstants;
import com.hogiabao7725.barofy.ai.dto.model.AiRagInternalResult;
import com.hogiabao7725.barofy.ai.dto.request.AiChatRequest;
import com.hogiabao7725.barofy.ai.dto.response.AiChatResponse;
import com.hogiabao7725.barofy.ai.dto.response.AiProductCardResponse;
import com.hogiabao7725.barofy.ai.service.AiChatService;
import com.hogiabao7725.barofy.entity.Product;
import com.hogiabao7725.barofy.service.ObjectStorageService;
import com.hogiabao7725.barofy.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.stereotype.Service;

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
        SearchRequest policySearchRequest = SearchRequest.builder()
                .query(userQuery)
                .topK(AiConstants.POLICY_TOP_K)
                .similarityThreshold(AiConstants.SIMILARITY_THRESHOLD)
                .filterExpression(new FilterExpressionBuilder()
                        .eq(AiConstants.METADATA_TYPE, AiConstants.METADATA_TYPE_POLICY)
                        .build())
                .build();

        List<Document> policyDocs = vectorStore.similaritySearch(policySearchRequest);
        log.debug("Retrieved {} policy documents for query: '{}'", policyDocs.size(), userQuery);

        // Step 3: Retrieve PRODUCT docs (type == 'PRODUCT')
        SearchRequest productSearchRequest = SearchRequest.builder()
                .query(userQuery)
                .topK(AiConstants.PRODUCT_TOP_K)
                .similarityThreshold(AiConstants.SIMILARITY_THRESHOLD)
                .filterExpression(new FilterExpressionBuilder()
                        .eq(AiConstants.METADATA_TYPE, AiConstants.METADATA_TYPE_PRODUCT)
                        .build())
                .build();

        List<Document> productDocs = vectorStore.similaritySearch(productSearchRequest);
        log.debug("Retrieved {} product documents for query: '{}'", productDocs.size(), userQuery);

        // Step 4: Live Database Hydration — fetch fresh price & stock
        List<UUID> candidateIds = productDocs.stream()
                .map(doc -> (String) doc.getMetadata().get(AiConstants.METADATA_PRODUCT_ID))
                .filter(Objects::nonNull)
                .map(UUID::fromString)
                .toList();

        Map<UUID, Product> productMap = candidateIds.isEmpty()
                ? Collections.emptyMap()
                : productService.getEntitiesWithCategoryByIds(candidateIds)
                .stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        // Step 5: Rank candidate products by 3-state inventory matrix
        List<Product> rankedProducts = candidateIds.stream()
                .map(productMap::get)
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingInt(product -> {
                            var status = determineProductStatus(product);
                            return getStatusPriority(status);
                        }
                ))
                .toList();

        // Step 6: Construct Augmented Context (policy + product)
        String policyContext = policyDocs.isEmpty()
                ? "Không có tài liệu chính sách liên quan."
                : policyDocs.stream()
                .map(Document::getText)
                .filter(Objects::nonNull)
                .collect(Collectors.joining("\n\n---\n\n"));

        String productContext;
        if (rankedProducts.isEmpty()) {
            productContext = "Không tìm thấy sản phẩm nào trong kho.";
        } else {
            StringBuilder sb = new StringBuilder();
            for (Product product : rankedProducts) {
                sb.append(String.format("""
                        - Mã ID: %s
                          Tên sản phẩm: %s
                          Danh mục: %s
                          Giá niêm yết: %,.0f VND
                          Số lượng tồn kho: %d
                          Trạng thái: %s
                          Đánh giá: %.1f sao (%d đánh giá)
                          Mô tả: %s
                        """,
                        product.getId(),
                        product.getName(),
                        product.getCategory().getName(),
                        product.getPrice(),
                        product.getStock(),
                        determineProductStatus(product).name(),
                        product.getAverageRating() != null ? product.getAverageRating() : BigDecimal.ZERO,
                        product.getTotalReviews() != null ? product.getTotalReviews() : 0,
                        product.getDescription() != null ? product.getDescription() : "Không có mô tả."
                )).append("\n");
            }
            productContext = sb.toString().trim();
        }

        // Step 7: Sliding window history (6 messages)
        List<AiChatRequest.ChatMessage> rawHistory = request.history();

        int fromIndex = Math.max(0, rawHistory.size() - AiConstants.MAX_HISTORY_MESSAGES);
        List<AiChatRequest.ChatMessage> recentHistory = rawHistory.subList(fromIndex, rawHistory.size());

        List<Message> historyMessages = recentHistory.stream()
                .map(msg -> switch (msg.role()) {
                    case USER -> (Message) new UserMessage(msg.content().trim());
                    case ASSISTANT -> (Message) new AssistantMessage(msg.content().trim());
                })
                .toList();

        // Step 8: Call Gemini LLM via ChatClient
        String augmentedUserPrompt = String.format("""
                [CHÍNH SÁCH CỬA HÀNG]
                %s
                [SẢN PHẨM PHÙ HỢP TRONG KHO]
                %s
                [CÂU HỎI CỦA KHÁCH HÀNG]
                %s
                [QUY TẮC CHỌN SẢN PHẨM CHO recommendedProductIds]
                1. Nếu câu hỏi là CHÍNH SÁCH, ĐỔI TRẢ, BẢO HÀNH CHUNG hoặc không có nhu cầu mua sắm: Trả về recommendedProductIds là danh sách rỗng [].
                2. Nếu câu hỏi là TÌM KIẾM, HỎI GIÁ hoặc TƯ VẤN MUA HÀNG: Chọn từ 1 đến tối đa 4 Mã ID sản phẩm phù hợp nhất trong [SẢN PHẨM PHÙ HỢP TRONG KHO].
                3. Tuyệt đối KHÔNG tự bịa ra Mã ID không có trong danh sách trên.
                """, policyContext, productContext, userQuery);

        AiRagInternalResult result = chatClient.prompt()
                .messages(historyMessages)
                .user(augmentedUserPrompt)
                .call()
                .entity(AiRagInternalResult.class);

        // Step 9: Assemble & return response
        String reply = (result != null && StringUtils.hasText(result.reply()))
                ? result.reply().trim()
                : "Xin lỗi bạn, Barofy AI tạm thời chưa thể phản hồi câu hỏi này. Bạn vui lòng thử lại sau nhé!";

        List<UUID> selectedProductIds = (result == null || result.recommendedProductIds() == null)
                ? List.of()
                : result.recommendedProductIds().stream()
                .map(this::toUuidOrNull)
                .filter(Objects::nonNull)
                .toList();

        List<AiProductCardResponse> suggestedProducts = selectedProductIds.stream()
                .map(productMap::get)
                .filter(Objects::nonNull)
                .limit(AiConstants.MAX_SUGGESTED_PRODUCTS)
                .map(product -> AiProductCardResponse.builder()
                        .id(product.getId())
                        .name(product.getName())
                        .price(product.getPrice())
                        .stock(product.getStock())
                        .status(determineProductStatus(product))
                        .imageUrl(objectStorageService.getPublicUrl(product.getThumbnailKey()))
                        .rating(product.getAverageRating())
                        .reviewsCount(product.getTotalReviews())
                        .categoryName(product.getCategory().getName())
                        .build())
                .toList();
        return new AiChatResponse(reply, suggestedProducts);
    }

    private AiProductCardResponse.Status determineProductStatus(Product product) {
        if (!product.isActive() || !product.getCategory().isActive()) {
            return AiProductCardResponse.Status.DISCONTINUED;
        }
        if (product.getStock() <= 0) {
            return AiProductCardResponse.Status.OUT_OF_STOCK;
        }
        return AiProductCardResponse.Status.IN_STOCK;
    }

    private int getStatusPriority(AiProductCardResponse.Status status) {
        return switch (status) {
            case IN_STOCK -> 0;
            case OUT_OF_STOCK -> 1;
            case DISCONTINUED -> 2;
        };
    }

    private UUID toUuidOrNull(String idStr) {
        if (idStr == null || idStr.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(idStr.trim());
        } catch (IllegalArgumentException e) {
            log.warn("Gemini returned invalid UUID format: '{}'", idStr);
            return null;
        }
    }
}
