package com.hogiabao7725.barofy.service.impl;

import com.hogiabao7725.barofy.dto.address.response.AddressResponse;
import com.hogiabao7725.barofy.dto.order.model.OrderPricing;
import com.hogiabao7725.barofy.dto.order.request.CreateOrderRequest;
import com.hogiabao7725.barofy.dto.order.response.OrderDetailResponse;
import com.hogiabao7725.barofy.dto.order.response.OrderItemPreviewResponse;
import com.hogiabao7725.barofy.dto.order.response.OrderItemResponse;
import com.hogiabao7725.barofy.dto.order.response.OrderSummaryResponse;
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
import com.hogiabao7725.barofy.service.*;
import com.hogiabao7725.barofy.util.IdParser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final DateTimeFormatter ORDER_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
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
        // 1. Parse and validate input identifiers
        UUID addressId = IdParser.parseUuid(request.addressId(), ErrorCode.ADDRESS_NOT_FOUND);
        List<UUID> cartItemUuids = request.cartItemIds().stream()
                .map(id -> IdParser.parseUuid(id, ErrorCode.CART_ITEM_NOT_FOUND))
                .toList();

        // 2. Fetch shipping address and checkout items sorted by Product ID (Global Lock Ordering)
        AddressResponse address = addressService.getAddressById(userId, addressId);
        List<CartItem> sortedItems = cartService.getCartItemsForCheckout(userId, cartItemUuids).stream()
                .sorted(Comparator.comparing(item -> item.getProduct().getId()))
                .toList();

        // 3. Validate availability, deduct stock atomically, and accumulate subtotal in a single pass
        BigDecimal subtotal = deductStockAndComputeSubtotal(sortedItems);

        // 4. Calculate financial breakdown and persist parent Order
        OrderPricing pricing = orderPricingCalculator.calculate(subtotal);
        Order savedOrder = persistOrder(userId, request.paymentMethod(), pricing, address, sortedItems);

        // 5. Persist OrderItem snapshots and remove purchased items from cart
        List<OrderItem> savedItems = persistOrderItems(savedOrder, sortedItems);
        cartService.removePurchasedItems(userId, cartItemUuids);

        // 6. Map and return Section-Based response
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
    public List<OrderSummaryResponse> getMyOrders(UUID userId) {
        List<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return orders.stream()
                .map(order -> {
                    OrderItemPreviewResponse preview = new OrderItemPreviewResponse(
                            order.getTotalItems(),
                            order.getFirstItemName(),
                            objectStorageService.getPublicUrl(order.getFirstItemImage())
                    );
                    return orderMapper.toSummaryResponse(order, preview, false);
                })
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDetailResponse getOrderDetail(UUID userId, UUID orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        List<OrderItem> items = orderItemRepository.findByOrderIdOrderByIdAsc(orderId);
        List<OrderItemResponse> itemResponses = items.stream()
                .map(item -> orderMapper.toItemResponse(
                        item,
                        objectStorageService.getPublicUrl(item.getProductImage())
                ))
                .toList();

        return orderMapper.toDetailResponse(order, itemResponses, false);
    }

    @Override
    @Transactional
    public OrderDetailResponse cancelOrder(UUID userId, UUID orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        if (!order.getStatus().canCancelByCustomer()) {
            throw new AppException(ErrorCode.ORDER_CANNOT_BE_CANCELLED);
        }

        List<OrderItem> items = orderItemRepository.findByOrderIdOrderByIdAsc(orderId);

        // Global Lock Ordering: restore stock sorted by product ID ascending
        items.stream()
                .filter(item -> item.getProduct() != null)
                .sorted(Comparator.comparing(item -> item.getProduct().getId()))
                .forEach(item -> productService.restoreStock(item.getProduct().getId(), item.getQuantity()));

        order.transitionTo(OrderStatus.CANCELLED);
        Order savedOrder = orderRepository.save(order);

        List<OrderItemResponse> itemResponses = items.stream()
                .map(item -> orderMapper.toItemResponse(
                        item,
                        objectStorageService.getPublicUrl(item.getProductImage())
                ))
                .toList();

        return orderMapper.toDetailResponse(savedOrder, itemResponses, false);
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
                .status(OrderStatus.CONFIRMED)
                .paymentMethod(paymentMethod)
                .paymentStatus(PaymentStatus.PAID)
                .confirmedAt(Instant.now())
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
}
