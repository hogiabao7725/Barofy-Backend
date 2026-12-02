package com.hogiabao7725.barofy.ai.dto.model;

import dev.langchain4j.model.output.structured.Description;

import java.util.List;

public record RagChatInternalResult(
        @Description("Main response for the customer in Vietnamese, formatted with clean Markdown")
        String reply,

        @Description("List of up to 4 most relevant product UUIDs from searchProducts results (empty list [] if policy-only query)")
        List<String> recommendedProductIds,

        @Description("List of up to 5 order numbers (e.g., ORD-...) from getMyOrders results (empty list [] if product-only or policy-only query)")
        List<String> recommendedOrderNumbers
) {
}
