package com.hogiabao7725.barofy.scheduler;

import com.hogiabao7725.barofy.config.properties.OrderExpirationProperties;
import com.hogiabao7725.barofy.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class ExpiredOrderScheduler {

    private final OrderService orderService;
    private final OrderExpirationProperties orderExpirationProperties;

    @Scheduled(fixedDelayString = "${app.order.expiration.fixed-delay-ms:60000}")
    public void cleanupExpiredOrders() {
        Instant cutoffTime = Instant.now().minus(orderExpirationProperties.ttl());
        List<UUID> expiredOrderIds = orderService.getExpiredPendingOrderIds(cutoffTime);

        if (expiredOrderIds.isEmpty()) {
            return;
        }

        log.info("Found {} expired pending order(s) before cutoff {}. Processing cleanup...",
                expiredOrderIds.size(), cutoffTime);

        int cancelledCount = 0;
        for (UUID orderId : expiredOrderIds) {
            try {
                orderService.cancelExpiredOrder(orderId);
                cancelledCount++;
            } catch (Exception ex) {
                log.error("Failed to cancel expired order [id={}]: {}", orderId, ex.getMessage(), ex);
            }
        }

        log.info("Finished cleanup batch. Successfully cancelled {}/{} expired order(s).",
                cancelledCount, expiredOrderIds.size());
    }
}
