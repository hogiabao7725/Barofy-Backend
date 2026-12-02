package com.hogiabao7725.barofy.ai.controller;

import com.hogiabao7725.barofy.ai.ingestion.KnowledgeBaseIngester;
import com.hogiabao7725.barofy.ai.ingestion.ProductVectorIndexer;
import com.hogiabao7725.barofy.dto.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/admin/ai/rag")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminRagController {

    private final KnowledgeBaseIngester knowledgeBaseIngester;
    private final ProductVectorIndexer productVectorIndexer;

    @PostMapping("/ingest-knowledge-base")
    public ApiResponse<Map<String, Object>> ingestKnowledgeBase() {
        int chunks = knowledgeBaseIngester.ingestKnowledgeBase();
        return ApiResponse.success(
                "Knowledge Base ingested successfully into Vector Store",
                Map.of("chunksCount", chunks)
        );
    }

    @PostMapping("/sync-products")
    public ApiResponse<Map<String, Object>> syncProducts() {
        int totalSynced = productVectorIndexer.syncAllProducts();
        return ApiResponse.success(
                "Products synchronized successfully into Vector Store",
                Map.of("productsCount", totalSynced)
        );
    }
}
