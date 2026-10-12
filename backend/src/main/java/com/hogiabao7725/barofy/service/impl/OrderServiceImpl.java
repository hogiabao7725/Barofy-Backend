package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.address.response.AddressResponse;
import com.hogiabao7725.barofy.dto.order.request.CreateOrderRequest;
import com.hogiabao7725.barofy.dto.order.request.UpdateOrderStatusRequest;
import com.hogiabao7725.barofy.dto.order.response.AdminOrderDetailResponse;
import com.hogiabao7725.barofy.dto.order.response.AdminOrderSummaryResponse;
import com.hogiabao7725.barofy.dto.order.response.OrderCustomerResponse;
import com.hogiabao7725.barofy.dto.order.response.OrderDetailResponse;
import com.hogiabao7725.barofy.dto.order.response.OrderItemResponse;
import com.hogiabao7725.barofy.dto.order.response.OrderShippingAddressResponse;
import com.hogiabao7725.barofy.dto.order.response.OrderSummaryResponse;
import com.hogiabao7725.barofy.entity.CartItem;
import com.hogiabao7725.barofy.entity.Order;
import com.hogiabao7725.barofy.entity.OrderItem;
import com.hogiabao7725.barofy.entity.Product;
import com.hogiabao7725.barofy.entity.User;
import com.hogiabao7725.barofy.enums.OrderStatus;
import com.hogiabao7725.barofy.enums.PaymentMethod;
import com.hogiabao7725.barofy.enums.PaymentStatus;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.mapper.OrderMapper;
import com.hogiabao7725.barofy.repository.OrderItemRepository;
import com.hogiabao7725.barofy.repository.OrderRepository;
import com.hogiabao7725.barofy.service.AddressService;
import com.hogiabao7725.barofy.service.CartService;
import com.hogiabao7725.barofy.service.ObjectStorageService;
import com.hogiabao7725.barofy.service.OrderService;
import com.hogiabao7725.barofy.service.ProductService;
import com.hogiabao7725.barofy.service.UserService;
import com.hogiabao7725.barofy.util.IdParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final BigDecimal STANDARD_SHIPPING_FEE = new BigDecimal("30000");
    private static final BigDecimal TAX_RATE = new BigDecimal("0.08");

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final AddressService addressService;
    private final CartService cartService;
    private final ProductService productService;
    private final UserService userService;
    private final ObjectStorageService objectStorageService;
    private final OrderMapper orderMapper;

    @Override
    @Transactional
    public OrderDetailResponse createOrder(UUID userId, CreateOrderRequest request) {
        // 1. Parse and validate input identifiers
        UUID addressId = IdParser.parseUuid(request.addressId(), ErrorCode.ADDRESS_NOT_FOUND);
        List<UUID> cartItemUuids = request.cartItemIds().stream()
                .map(id -> IdParser.parseUuid(id, ErrorCode.CART_ITEM_NOT_FOUND))
                .toList();

        // 2. Fetch checkout items and shipping address
        List<CartItem> cartItems = cartService.getCartItemsForCheckout(userId, cartItemUuids);
        AddressResponse address = addressService.getAddressById(userId, addressId);

        // 3. Sort items by product ID
        List<CartItem> sortedItems = sortCartItemsByProductId(cartItems);

        // 4. Validate and reduce stock, then calculate subtotal
        BigDecimal subtotal = processStockDeductionAndComputeSubtotal(sortedItems);

        // 5. Persist order with immutable address snapshot
        Order savedOrder = persistOrder(userId, request.paymentMethod(), subtotal, address);

        // 6. Persist item snapshots and clear cart
        List<OrderItem> savedItems = persistOrderItems(savedOrder, sortedItems);
        cartService.removePurchasedItems(userId, cartItemUuids);

        // 7. Map and return response
        List<OrderItemResponse> itemResponses = mapToOrderItemResponses(savedItems);
        OrderShippingAddressResponse addressResponse = orderMapper.toShippingAddressResponse(savedOrder);
        return orderMapper.toDetailResponse(savedOrder, addressResponse, itemResponses, false);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderSummaryResponse> getMyOrders(UUID userId) {
        List<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
        if (orders.isEmpty()) {
            return List.of();
        }

        List<UUID> orderIds = orders.stream().map(Order::getId).toList();
        List<OrderItem> allItems = orderItemRepository.findByOrderIdInOrderByIdAsc(orderIds);

        Map<UUID, List<OrderItem>> itemsByOrderId = allItems.stream()
                .collect(Collectors.groupingBy(item -> item.getOrder().getId()));

        return orders.stream()
                .map(order -> buildSummaryResponse(order, itemsByOrderId.get(order.getId())))
                .toList();
    }

    private OrderSummaryResponse buildSummaryResponse(Order order, List<OrderItem> items) {
        if (items == null || items.isEmpty()) {
            return orderMapper.toSummaryResponse(order, 0, null, null, false);
        }

        int totalItems = 0;
        for (OrderItem item : items) {
            totalItems += item.getQuantity();
        }

        OrderItem firstItem = items.getFirst();
        String firstItemImage = firstItem.getProductImage() != null
                ? objectStorageService.getPublicUrl(firstItem.getProductImage())
                : null;

        return orderMapper.toSummaryResponse(
                order,
                totalItems,
                firstItemImage,
                firstItem.getProductName(),
                false
        );
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDetailResponse getOrderDetail(UUID userId, String id) {
        UUID orderId = IdParser.parseUuid(id, ErrorCode.ORDER_NOT_FOUND);
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        List<OrderItem> items = orderItemRepository.findByOrderIdOrderByIdAsc(orderId);
        List<OrderItemResponse> itemResponses = mapToOrderItemResponses(items);
        OrderShippingAddressResponse addressResponse = orderMapper.toShippingAddressResponse(order);

        return orderMapper.toDetailResponse(order, addressResponse, itemResponses, false);
    }

    @Override
    @Transactional
    public OrderDetailResponse cancelOrder(UUID userId, String id) {
        UUID orderId = IdParser.parseUuid(id, ErrorCode.ORDER_NOT_FOUND);
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        if (order.getStatus() != OrderStatus.CONFIRMED && order.getStatus() != OrderStatus.PENDING) {
            throw new AppException(ErrorCode.ORDER_CANNOT_BE_CANCELLED);
        }

        List<OrderItem> items = orderItemRepository.findByOrderIdOrderByIdAsc(orderId);
        restoreStockForOrderItems(items);

        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelledAt(Instant.now());
        Order updatedOrder = orderRepository.save(order);

        List<OrderItemResponse> itemResponses = mapToOrderItemResponses(items);
        OrderShippingAddressResponse addressResponse = orderMapper.toShippingAddressResponse(updatedOrder);

        return orderMapper.toDetailResponse(updatedOrder, addressResponse, itemResponses, false);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminOrderSummaryResponse> getAllOrdersForAdmin() {
        List<Order> orders = orderRepository.findAllByOrderByCreatedAtDesc();
        if (orders.isEmpty()) {
            return List.of();
        }

        List<UUID> orderIds = orders.stream().map(Order::getId).toList();
        List<OrderItem> allItems = orderItemRepository.findByOrderIdInOrderByIdAsc(orderIds);

        Map<UUID, List<OrderItem>> itemsByOrderId = allItems.stream()
                .collect(Collectors.groupingBy(item -> item.getOrder().getId()));

        return orders.stream().map(order -> {
            List<OrderItem> items = itemsByOrderId.get(order.getId());
            int totalItems = 0;
            String firstItemName = null;
            String firstItemImage = null;

            if (items != null && !items.isEmpty()) {
                for (OrderItem item : items) {
                    totalItems += item.getQuantity();
                }
                OrderItem firstItem = items.getFirst();
                firstItemName = firstItem.getProductName();
                if (firstItem.getProductImage() != null) {
                    firstItemImage = objectStorageService.getPublicUrl(firstItem.getProductImage());
                }
            }

            OrderCustomerResponse customer = orderMapper.toCustomerResponse(order.getUser());
            return orderMapper.toAdminSummaryResponse(order, customer, totalItems, firstItemName, firstItemImage);
        }).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AdminOrderDetailResponse getOrderDetailForAdmin(String id) {
        UUID orderId = IdParser.parseUuid(id, ErrorCode.ORDER_NOT_FOUND);
        Order order = orderRepository.findWithUserById(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        List<OrderItem> items = orderItemRepository.findByOrderIdOrderByIdAsc(orderId);
        List<OrderItemResponse> itemResponses = mapToOrderItemResponses(items);
        OrderShippingAddressResponse addressResponse = orderMapper.toShippingAddressResponse(order);
        OrderCustomerResponse customer = orderMapper.toCustomerResponse(order.getUser());

        return orderMapper.toAdminDetailResponse(order, customer, addressResponse, itemResponses);
    }

    @Override
    @Transactional
    public AdminOrderDetailResponse updateOrderStatusForAdmin(String id, UpdateOrderStatusRequest request) {
        UUID orderId = IdParser.parseUuid(id, ErrorCode.ORDER_NOT_FOUND);
        Order order = orderRepository.findWithUserById(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        OrderStatus currentStatus = order.getStatus();
        OrderStatus targetStatus = request.status();

        validateStatusTransition(currentStatus, targetStatus);

        Instant now = Instant.now();
        order.setStatus(targetStatus);

        List<OrderItem> items = orderItemRepository.findByOrderIdOrderByIdAsc(orderId);

        switch (targetStatus) {
            case CONFIRMED -> {
                if (order.getConfirmedAt() == null) {
                    order.setConfirmedAt(now);
                }
            }
            case SHIPPED -> order.setShippedAt(now);
            case DELIVERED -> order.setDeliveredAt(now);
            case CANCELLED -> {
                order.setCancelledAt(now);
                restoreStockForOrderItems(items);
            }
            default -> throw new AppException(ErrorCode.ORDER_STATUS_INVALID);
        }

        Order updatedOrder = orderRepository.save(order);

        List<OrderItemResponse> itemResponses = mapToOrderItemResponses(items);
        OrderShippingAddressResponse addressResponse = orderMapper.toShippingAddressResponse(updatedOrder);
        OrderCustomerResponse customer = orderMapper.toCustomerResponse(updatedOrder.getUser());

        return orderMapper.toAdminDetailResponse(updatedOrder, customer, addressResponse, itemResponses);
    }

    private void validateStatusTransition(OrderStatus current, OrderStatus target) {
        if (current == target) {
            throw new AppException(ErrorCode.ORDER_STATUS_INVALID);
        }

        boolean isValid = switch (current) {
            case PENDING -> target == OrderStatus.CONFIRMED || target == OrderStatus.CANCELLED;
            case CONFIRMED -> target == OrderStatus.SHIPPED || target == OrderStatus.CANCELLED;
            case SHIPPED -> target == OrderStatus.DELIVERED || target == OrderStatus.CANCELLED;
            case DELIVERED, CANCELLED -> false;
        };

        if (!isValid) {
            throw new AppException(ErrorCode.ORDER_STATUS_INVALID);
        }
    }

    private void restoreStockForOrderItems(List<OrderItem> items) {
        List<OrderItem> sortedItems = items.stream()
                .filter(item -> item.getProduct() != null)
                .sorted(Comparator.comparing(item -> item.getProduct().getId()))
                .toList();

        for (OrderItem item : sortedItems) {
            productService.restoreStock(item.getProduct().getId(), item.getQuantity());
        }
    }

    // Sorts cart items in ascending order by product ID to enforce global lock ordering
    private List<CartItem> sortCartItemsByProductId(List<CartItem> cartItems) {
        return cartItems.stream()
                .sorted(Comparator.comparing(item -> item.getProduct().getId()))
                .toList();
    }

    // Validates stock, deducts inventory atomically, and calculates subtotal.
    private BigDecimal processStockDeductionAndComputeSubtotal(List<CartItem> items) {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem item : items) {
            Product product = item.getProduct();
            if (!product.isActive() || (product.getCategory() != null && !product.getCategory().isActive())) {
                throw new AppException(ErrorCode.PRODUCT_NOT_AVAILABLE);
            }

            productService.deductStock(product.getId(), item.getQuantity());

            BigDecimal itemSubtotal = product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            subtotal = subtotal.add(itemSubtotal);
        }
        return subtotal;
    }

    // Calculates tax, shipping, and persists the parent Order entity
    private Order persistOrder(UUID userId, PaymentMethod paymentMethod, BigDecimal subtotal, AddressResponse address) {
        BigDecimal shippingFee = STANDARD_SHIPPING_FEE;
        BigDecimal taxAmount = subtotal.multiply(TAX_RATE).setScale(0, RoundingMode.HALF_UP);
        BigDecimal totalAmount = subtotal.add(shippingFee).add(taxAmount);

        User user = userService.getReferenceById(userId);
        Instant now = Instant.now();

        Order order = Order.builder()
                .user(user)
                .orderNumber(generateOrderNumber())
                .status(OrderStatus.CONFIRMED)
                .paymentMethod(paymentMethod)
                .paymentStatus(PaymentStatus.PAID)
                .subtotalAmount(subtotal)
                .shippingFee(shippingFee)
                .taxAmount(taxAmount)
                .totalAmount(totalAmount)
                .confirmedAt(now)
                .build();

        orderMapper.copyShippingAddress(order, address);
        log.info("Order ID before save: {}", order.getId());
        return orderRepository.save(order);
    }

    // Creates and batch-saves immutable order item snapshots
    private List<OrderItem> persistOrderItems(Order savedOrder, List<CartItem> items) {
        List<OrderItem> orderItems = items.stream()
                .map(item -> {
                    Product product = item.getProduct();
                    BigDecimal itemSubtotal = product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                    return OrderItem.createSnapshot(savedOrder, product, item.getQuantity(), itemSubtotal);
                })
                .toList();

        return orderItemRepository.saveAll(orderItems);
    }

    // Maps persisted OrderItems to response DTOs including resolved public image URLs.
    private List<OrderItemResponse> mapToOrderItemResponses(List<OrderItem> savedItems) {
        return savedItems.stream()
                .map(item -> {
                    String imageUrl = objectStorageService.getPublicUrl(item.getProductImage());
                    return orderMapper.toItemResponse(item, imageUrl);
                })
                .toList();
    }

    private String generateOrderNumber() {
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomPart = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        return "ORD-" + datePart + "-" + randomPart;
    }
}
