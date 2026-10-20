package com.hogiabao7725.barofy.scheduler;

import com.hogiabao7725.barofy.config.properties.OrderExpirationProperties;
import com.hogiabao7725.barofy.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExpiredOrderSchedulerTest {

    @Mock
    private OrderService orderService;

    @Mock
    private OrderExpirationProperties orderExpirationProperties;

    @InjectMocks
    private ExpiredOrderScheduler expiredOrderScheduler;

    @BeforeEach
    void setUp() {
        lenient().when(orderExpirationProperties.ttl()).thenReturn(Duration.ofMinutes(7));
    }

    @Test
    @DisplayName("Should cancel each expired order successfully")
    void shouldCancelEachExpiredOrderSuccessfully() {
        UUID orderId1 = UUID.randomUUID();
        UUID orderId2 = UUID.randomUUID();

        when(orderService.getExpiredPendingOrderIds(any(Instant.class)))
                .thenReturn(List.of(orderId1, orderId2));

        expiredOrderScheduler.cleanupExpiredOrders();

        verify(orderService).cancelExpiredOrder(orderId1);
        verify(orderService).cancelExpiredOrder(orderId2);
    }

    @Test
    @DisplayName("Should continue processing remaining orders when an individual order fails (failure isolation)")
    void shouldContinueProcessingWhenOneFails() {
        UUID faultyOrderId = UUID.randomUUID();
        UUID healthyOrderId = UUID.randomUUID();

        when(orderService.getExpiredPendingOrderIds(any(Instant.class)))
                .thenReturn(List.of(faultyOrderId, healthyOrderId));

        doThrow(new RuntimeException("Simulated unexpected failure"))
                .when(orderService).cancelExpiredOrder(faultyOrderId);

        expiredOrderScheduler.cleanupExpiredOrders();

        verify(orderService).cancelExpiredOrder(faultyOrderId);
        verify(orderService).cancelExpiredOrder(healthyOrderId);
    }

    @Test
    @DisplayName("Should do nothing when no expired orders are found")
    void shouldDoNothingWhenNoExpiredOrders() {
        when(orderService.getExpiredPendingOrderIds(any(Instant.class)))
                .thenReturn(List.of());

        expiredOrderScheduler.cleanupExpiredOrders();

        verify(orderService, never()).cancelExpiredOrder(any());
    }
}
