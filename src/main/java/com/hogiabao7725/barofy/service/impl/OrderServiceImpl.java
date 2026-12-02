package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.address.response.AddressResponse;
import com.hogiabao7725.barofy.dto.order.model.OrderPricing;
import com.hogiabao7725.barofy.dto.order.model.OrderStatusCount;
import com.hogiabao7725.barofy.dto.order.request.CreateOrderRequest;
import com.hogiabao7725.barofy.dto.order.request.OrderFilterRequest;
import com.hogiabao7725.barofy.dto.order.response.OrderDetailResponse;
import com.hogiabao7725.barofy.dto.order.response.OrderItemPreviewResponse;
import com.hogiabao7725.barofy.dto.order.response.OrderItemResponse;
import com.hogiabao7725.barofy.dto.order.response.OrderStatusCountResponse;
import com.hogiabao7725.barofy.dto.order.response.OrderSummaryResponse;
import com.hogiabao7725.barofy.dto.review.model.OrderReviewCount;
import com.hogiabao7725.barofy.entity.CartItem;
import com.hogiabao7725.barofy.entity.Order;
import com.hogiabao7725.barofy.entity.OrderItem;
import com.hogiabao7725.barofy.entity.Product;
import com.hogiabao7725.barofy.enums.OrderStatus;
import com.hogiabao7725.barofy.enums.PaymentMethod;
import com.hogiabao7725.barofy.enums.PaymentStatus;
import com.hogiabao7725.barofy.exception.AppException;
import com.hogiabao7725.barofy.exception.ErrorCode;
import com.hogiabao7725.barofy.mapper.OrderMapper;
import com.hogiabao7725.barofy.repository.OrderItemRepository;
import com.hogiabao7725.barofy.repository.OrderRepository;
import com.hogiabao7725.barofy.repository.ReviewRepository;
import com.hogiabao7725.barofy.repository.specification.OrderSpecifications;
import com.hogiabao7725.barofy.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final DateTimeFormatter ORDER_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    private static final String FIELD_CREATED_AT = "createdAt";
    private static final String FIELD_UPDATED_AT = "updatedAt";

    private static final String SORT_CREATED_AT_ASC = "created_at_asc";
    private static final String SORT_CREATED_AT_DESC = "created_at_desc";
    private static final String SORT_UPDATED_AT_DESC = "updated_at_desc";
    private static final String SORT_UPDATED_AT_ASC = "updated_at_asc";

    private static final Sort DEFAULT_SORT = Sort.by(Sort.Direction.DESC, FIELD_CREATED_AT);

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ReviewRepository reviewRepository;
    private final AddressService addressService;
    private final CartService cartService;
    private final ProductService productService;
    private final OrderPricingCalculator orderPricingCalculator;
    private final UserService userService;
    private final OrderMapper orderMapper;
    private final ObjectStorageService objectStorageService;

    @Override
    @Transactional
    public OrderDetailResponse createOrder(UUID userId, CreateOrderRequest request) {
        // 1. Fetch shipping address and checkout items sorted by Product ID (Global Lock Ordering)
        AddressResponse address = addressService.getAddressById(userId, request.addressId());
        List<CartItem> sortedItems = cartService.getCartItemsForCheckout(userId, request.cartItemIds()).stream()
                .sorted(Comparator.comparing(item -> item.getProduct().getId()))
                .toList();

        // 2. Validate availability, deduct stock atomically, and accumulate subtotal in a single pass
        BigDecimal subtotal = deductStockAndComputeSubtotal(sortedItems);

        // 3. Calculate financial breakdown and persist parent Order
        OrderPricing pricing = orderPricingCalculator.calculate(subtotal);
        Order savedOrder = persistOrder(userId, request.paymentMethod(), pricing, address, sortedItems);

        // 4. Persist OrderItem snapshots and remove purchased items from cart
        List<OrderItem> savedItems = persistOrderItems(savedOrder, sortedItems);
        cartService.removePurchasedItems(userId, request.cartItemIds());

        // 5. Map and return Section-Based response
        List<OrderItemResponse> itemResponses = savedItems.stream()
                .map(item -> orderMapper.toItemResponse(
                        item,
                        objectStorageService.getPublicUrl(item.getProductImage())
                ))
                .toList();

        return orderMapper.toDetailResponse(savedOrder, itemResponses, false);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderSummaryResponse> getMyOrders(UUID userId, OrderFilterRequest request) {
        Specification<Order> spec = OrderSpecifications.byCustomer(userId, request);
        Sort sort = resolveSort(request != null ? request.sort() : null);

        List<Order> orders = orderRepository.findAll(spec, sort);

        List<UUID> deliveredOrderIds = orders.stream()
                .filter(order -> order.getStatus() == OrderStatus.DELIVERED)
                .map(Order::getId)
                .toList();

        Map<UUID, Long> reviewCountMap = deliveredOrderIds.isEmpty()
                ? Collections.emptyMap()
                : reviewRepository.countReviewsByOrderIds(deliveredOrderIds).stream()
                        .collect(Collectors.toMap(OrderReviewCount::getOrderId, OrderReviewCount::getReviewCount));

        return orders.stream()
                .map(order -> {
                    boolean hasReviewed = order.getStatus() == OrderStatus.DELIVERED
                            && reviewCountMap.getOrDefault(order.getId(), 0L) >= order.getTotalItems();

                    OrderItemPreviewResponse preview = new OrderItemPreviewResponse(
                            order.getTotalItems(),
                            order.getFirstItemName(),
                            objectStorageService.getPublicUrl(order.getFirstItemImage())
                    );
                    return orderMapper.toSummaryResponse(order, preview, hasReviewed);
                })
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OrderStatusCountResponse getMyOrderStatusCounts(UUID userId) {
        List<OrderStatusCount> counts = orderRepository.countOrdersByStatus(userId);
        return OrderStatusCountResponse.from(counts);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDetailResponse getOrderDetail(UUID userId, UUID orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));
        return buildOrderDetailResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<OrderDetailResponse> getOrderDetailByOrderNumber(UUID userId, String orderNumber) {
        return orderRepository.findByOrderNumberIgnoreCaseAndUserId(orderNumber, userId)
                .map(this::buildOrderDetailResponse);
    }

    private OrderDetailResponse buildOrderDetailResponse(Order order) {
        UUID orderId = order.getId();
        boolean hasReviewed = order.getStatus() == OrderStatus.DELIVERED
                && reviewRepository.countByOrderId(orderId) >= order.getTotalItems();

        List<OrderItem> items = orderItemRepository.findByOrderIdOrderByIdAsc(orderId);
        List<OrderItemResponse> itemResponses = items.stream()
                .map(item -> orderMapper.toItemResponse(
                        item,
                        objectStorageService.getPublicUrl(item.getProductImage())
                ))
                .toList();

        return orderMapper.toDetailResponse(order, itemResponses, hasReviewed);
    }

    @Override
    @Transactional
    public OrderDetailResponse cancelOrder(UUID userId, UUID orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        if (!order.canCancelByCustomer()) {
            throw new AppException(ErrorCode.ORDER_CANNOT_BE_CANCELLED);
        }

        List<OrderItem> items = restoreStockForOrder(orderId);

        order.cancel();
        Order savedOrder = orderRepository.save(order);

        List<OrderItemResponse> itemResponses = items.stream()
                .map(item -> orderMapper.toItemResponse(
                        item,
                        objectStorageService.getPublicUrl(item.getProductImage())
                ))
                .toList();

        return orderMapper.toDetailResponse(savedOrder, itemResponses, false);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> getEntitiesByOrderNumberInAndUserId(Collection<String> orderNumbers, UUID userId) {
        if (orderNumbers == null || orderNumbers.isEmpty()) {
            return List.of();
        }
        return orderRepository.findAllByOrderNumberInAndUserId(orderNumbers, userId);
    }

    private BigDecimal deductStockAndComputeSubtotal(List<CartItem> items) {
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

    private Order persistOrder(
            UUID userId,
            PaymentMethod paymentMethod,
            OrderPricing pricing,
            AddressResponse address,
            List<CartItem> items
    ) {
        CartItem firstItem = items.getFirst();
        Product firstProduct = firstItem.getProduct();

        Order order = Order.builder()
                .user(userService.getReferenceById(userId))
                .orderNumber(generateOrderNumber())
                .status(OrderStatus.PENDING)
                .paymentMethod(paymentMethod)
                .paymentStatus(PaymentStatus.PENDING)
                .totalItems(items.size())
                .firstItemName(firstProduct.getName())
                .firstItemImage(firstProduct.getThumbnailKey())
                .build();

        orderMapper.copyPricing(order, pricing);
        orderMapper.copyShippingAddress(order, address);

        return orderRepository.save(order);
    }

    private List<OrderItem> persistOrderItems(Order savedOrder, List<CartItem> items) {
        List<OrderItem> orderItems = items.stream()
                .map(item -> OrderItem.createSnapshot(savedOrder, item.getProduct(), item.getQuantity()))
                .toList();

        return orderItemRepository.saveAll(orderItems);
    }

    private String generateOrderNumber() {
        String datePart = LocalDate.now().format(ORDER_DATE_FORMATTER);
        String randomPart = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        return "ORD-" + datePart + "-" + randomPart;
    }

    @Override
    @Transactional(readOnly = true)
    public Order getEntityByIdAndUserId(UUID orderId, UUID userId) {
        return orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasProduct(UUID orderId, UUID productId) {
        return orderItemRepository.existsByOrderIdAndProductId(orderId, productId);
    }

    @Override
    @Transactional
    public Order save(Order order) {
        return orderRepository.save(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UUID> getExpiredPendingOrderIds(Instant cutoffTime) {
        return orderRepository.findExpiredOrderIds(OrderStatus.PENDING, cutoffTime);
    }

    @Override
    @Transactional
    public void cancelExpiredOrder(UUID orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            log.warn("Order [id={}] not found when attempting to cancel expired order", orderId);
            return;
        }

        if (order.getStatus() != OrderStatus.PENDING) {
            log.info("Order [id={}] is no longer PENDING (current status={}). Skipping expiration cancellation.",
                    orderId, order.getStatus());
            return;
        }

        restoreStockForOrder(orderId);
        order.cancel();
        orderRepository.save(order);
        log.info("Cancelled expired order [id={}, number={}]", order.getId(), order.getOrderNumber());
    }

    private List<OrderItem> restoreStockForOrder(UUID orderId) {
        List<OrderItem> items = orderItemRepository.findByOrderIdOrderByIdAsc(orderId);

        // Global Lock Ordering: restore stock sorted by product ID ascending
        items.stream()
                .filter(item -> item.getProduct() != null)
                .sorted(Comparator.comparing(item -> item.getProduct().getId()))
                .forEach(item -> productService.restoreStock(item.getProduct().getId(), item.getQuantity()));

        return items;
    }

    private Sort resolveSort(String sortParam) {
        if (!StringUtils.hasText(sortParam)) {
            return DEFAULT_SORT;
        }

        return switch (sortParam.trim().toLowerCase(Locale.ROOT)) {
            case SORT_UPDATED_AT_DESC -> Sort.by(Sort.Direction.DESC, FIELD_UPDATED_AT);
            case SORT_UPDATED_AT_ASC -> Sort.by(Sort.Direction.ASC, FIELD_UPDATED_AT);
            case SORT_CREATED_AT_ASC -> Sort.by(Sort.Direction.ASC, FIELD_CREATED_AT);
            default -> DEFAULT_SORT;
        };
    }
}
