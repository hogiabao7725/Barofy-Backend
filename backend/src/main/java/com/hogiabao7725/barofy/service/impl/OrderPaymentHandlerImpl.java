package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.entity.Order;
import com.hogiabao7725.barofy.entity.OrderItem;
import com.hogiabao7725.barofy.enums.OrderStatus;
import com.hogiabao7725.barofy.enums.PaymentStatus;
import com.hogiabao7725.barofy.repository.OrderItemRepository;
import com.hogiabao7725.barofy.repository.OrderRepository;
import com.hogiabao7725.barofy.service.OrderPaymentHandler;
import com.hogiabao7725.barofy.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderPaymentHandlerImpl implements OrderPaymentHandler {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductService productService;

    @Override
    @Transactional
    public void onPaymentSuccess(UUID orderId) {
        // Check if the order exists
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            log.warn("Order not found with ID [{}] on payment success webhook", orderId);
            return;
        }

        // Skip if payment already completed (Idempotency)
        if (order.isPaid()) {
            log.info("Order [id={}, number={}] is already PAID. Skipping duplicate event.",
                    order.getId(), order.getOrderNumber());
            return;
        }

        // Handle paid but cancelled order
        if (order.getStatus() == OrderStatus.CANCELLED) {
            log.error("CRITICAL: Payment succeeded for CANCELLED order [id={}, number={}]. Requires manual review.",
                    order.getId(), order.getOrderNumber());
            order.confirmPayment();
            orderRepository.save(order);
            return;
        }

        // Confirm payment and mark paid (Happy Path)
        order.confirmPayment();
        orderRepository.save(order);
        log.info("Order [id={}, number={}] confirmed and marked as PAID", order.getId(), order.getOrderNumber());
    }

    @Override
    @Transactional
    public void onPaymentFailure(UUID orderId, String failureReason) {
        // Check if the order exists
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            log.warn("Order not found with ID [{}] on payment failure webhook", orderId);
            return;
        }

        // Skip if already paid or cancelled
        if (order.isPaid() || order.getStatus() == OrderStatus.CANCELLED) {
            log.info("Order [id={}, number={}] is already {}. Skipping failure update.",
                    order.getId(), order.getOrderNumber(), order.getStatus());
            return;
        }

        // Mark payment status as failed (Happy path)
        order.failPayment();
        orderRepository.save(order);
        log.warn("Order [id={}, number={}] payment attempt failed: {}",
                order.getId(), order.getOrderNumber(), failureReason);
    }

    @Override
    @Transactional
    public void onPaymentCancelled(UUID orderId, String reason) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            log.warn("Order not found with ID [{}] on payment cancellation webhook", orderId);
            return;
        }

        // Skip if already cancelled (Idempotency)
        if (order.getStatus() == OrderStatus.CANCELLED) {
            log.info("Order [id={}, number={}] is already CANCELLED. Skipping duplicate event.",
                    order.getId(), order.getOrderNumber());
            return;
        }

        // Skip if order already paid
        if (order.isPaid()) {
            log.warn("Attempted to cancel already PAID order [id={}, number={}]. Skipping.",
                    order.getId(), order.getOrderNumber());
            return;
        }

        // Restore product inventory and Cancel order (Happy path)
        restoreStockForOrder(order.getId());
        order.cancel();
        orderRepository.save(order);
        log.info("Order [id={}, number={}] cancelled and inventory restored. Reason: {}",
                order.getId(), order.getOrderNumber(), reason);
    }

    @Override
    @Transactional
    public void onChargeRefunded(String paymentIntentId, long amountRefunded) {
        Order order = orderRepository.findByPaymentIntentId(paymentIntentId).orElse(null);
        if (order == null) {
            log.warn("Order not found with paymentIntentId [{}] on charge.refunded webhook", paymentIntentId);
            return;
        }

        // Skip if payment already refunded (Idempotency)
        if (order.getPaymentStatus() == PaymentStatus.REFUNDED) {
            log.info("Order [id={}, number={}] is already REFUNDED. Skipping duplicate event.",
                    order.getId(), order.getOrderNumber());
            return;
        }

        // Restore stock and log if confirmed
        boolean wasConfirmed = order.getStatus() == OrderStatus.CONFIRMED;
        if (wasConfirmed) {
            restoreStockForOrder(order.getId());
            log.info("Order [id={}, number={}] cancelled and inventory restored due to refund",
                    order.getId(), order.getOrderNumber());
        }

        // Refund payment and save changes
        order.refundPayment();
        orderRepository.save(order);
        log.info("Order [id={}, number={}] marked as REFUNDED [amount={}]",
                order.getId(), order.getOrderNumber(), amountRefunded);
    }

    private void restoreStockForOrder(UUID orderId) {
        List<OrderItem> items = orderItemRepository.findByOrderIdOrderByIdAsc(orderId);

        // Global Lock Ordering: restore stock sorted by product ID ascending
        items.stream()
                .filter(item -> item.getProduct() != null)
                .sorted(Comparator.comparing(item -> item.getProduct().getId()))
                .forEach(item -> productService.restoreStock(item.getProduct().getId(), item.getQuantity()));
    }
}
