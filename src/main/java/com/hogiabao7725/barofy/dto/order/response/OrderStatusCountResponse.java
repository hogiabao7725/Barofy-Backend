package com.hogiabao7725.barofy.dto.order.response;

import com.hogiabao7725.barofy.dto.order.model.OrderStatusCount;
import com.hogiabao7725.barofy.enums.OrderStatus;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public record OrderStatusCountResponse(
        long all,
        long pending,
        long confirmed,
        long shipped,
        long delivered,
        long cancelled
) {

    public static OrderStatusCountResponse from(List<OrderStatusCount> counts) {
        if (counts == null || counts.isEmpty()) {
            return new OrderStatusCountResponse(0, 0, 0, 0, 0, 0);
        }

        Map<OrderStatus, Long> countMap = counts.stream()
                .filter(c -> c.getStatus() != null && c.getCount() != null)
                .collect(Collectors.toMap(OrderStatusCount::getStatus, OrderStatusCount::getCount));

        long pending = countMap.getOrDefault(OrderStatus.PENDING, 0L);
        long confirmed = countMap.getOrDefault(OrderStatus.CONFIRMED, 0L);
        long shipped = countMap.getOrDefault(OrderStatus.SHIPPED, 0L);
        long delivered = countMap.getOrDefault(OrderStatus.DELIVERED, 0L);
        long cancelled = countMap.getOrDefault(OrderStatus.CANCELLED, 0L);
        long all = pending + confirmed + shipped + delivered + cancelled;

        return new OrderStatusCountResponse(all, pending, confirmed, shipped, delivered, cancelled);
    }
}
