package com.hogiabao7725.barofy.ai.tool;

import com.hogiabao7725.barofy.ai.constant.RagConstants;
import com.hogiabao7725.barofy.ai.constant.RagPromptConstants;
import com.hogiabao7725.barofy.dto.order.request.OrderFilterRequest;
import com.hogiabao7725.barofy.dto.order.response.OrderDetailResponse;
import com.hogiabao7725.barofy.dto.order.response.OrderShippingAddressResponse;
import com.hogiabao7725.barofy.dto.order.response.OrderSummaryResponse;
import com.hogiabao7725.barofy.enums.OrderStatus;
import com.hogiabao7725.barofy.security.SecurityUtils;
import com.hogiabao7725.barofy.service.OrderService;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Collectors;

@Component(OrderTools.BEAN_NAME)
@RequiredArgsConstructor
@Slf4j
public class OrderTools {

    public static final String BEAN_NAME = "orderTools";

    private static final Locale VN_LOCALE = Locale.of("vi", "VN");
    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(VN_ZONE);

    private final OrderService orderService;

    @Tool("Retrieve recent orders of the currently authenticated customer, optionally filtered by order status.")
    public String getMyOrders(
            @P(value = "Optional order status filter: PENDING, CONFIRMED, SHIPPED, DELIVERED, or CANCELLED. Omit or pass null to fetch all recent orders.", required = false)
            String status
    ) {
        UUID currentUserId = SecurityUtils.getCurrentUserIdOrNull();
        if (currentUserId == null) {
            return "UNAUTHENTICATED: Customer is not logged in. Politely ask them to log in to view their orders.";
        }

        OrderStatus parsedStatus = null;
        if (status != null && !status.isBlank()) {
            try {
                parsedStatus = OrderStatus.valueOf(status.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                String validStatuses = Arrays.stream(OrderStatus.values())
                        .map(Enum::name)
                        .collect(Collectors.joining(", "));
                return "INVALID_STATUS: Unknown status '" + status + "'. Valid values: " + validStatuses;
            }
        }

        log.debug("Executing OrderTools.getMyOrders for userId={}, status={}", currentUserId, parsedStatus);

        OrderFilterRequest filterRequest = new OrderFilterRequest(parsedStatus, null);

        List<OrderSummaryResponse> orders = orderService.getMyOrders(currentUserId, filterRequest);
        if (orders == null || orders.isEmpty()) {
            return parsedStatus == null
                    ? "NO_ORDERS_FOUND: This customer has not placed any orders yet."
                    : "NO_ORDERS_FOUND: No orders found with status " + parsedStatus.name() + ".";
        }

        return formatOrderSummaries(orders.stream().limit(RagConstants.ORDER_TOOL_MAX_RESULTS).toList());
    }

    @Tool("Retrieve full details of a specific order belonging to the currently authenticated customer by order number.")
    public String getOrderDetail(
            @P("The order number, e.g., ORD-20261202-001")
            String orderNumber
    ) {
        UUID currentUserId = SecurityUtils.getCurrentUserIdOrNull();
        if (currentUserId == null) {
            return "UNAUTHENTICATED: Customer is not logged in. Politely ask them to log in to view order details.";
        }

        if (orderNumber == null || orderNumber.isBlank()) {
            return "INVALID_ARGUMENT: Order number must not be empty.";
        }

        String trimmed = orderNumber.trim();
        log.debug("Executing OrderTools.getOrderDetail for userId={}, orderNumber={}", currentUserId, trimmed);

        return orderService.getOrderDetailByOrderNumber(currentUserId, trimmed)
                .map(this::formatOrderDetail)
                .orElse("ORDER_NOT_FOUND: No order matching '" + orderNumber + "' was found for this customer.");
    }

    private String formatOrderDetail(OrderDetailResponse d) {
        OrderShippingAddressResponse addr = d.shippingAddress();
        String fullAddress = String.join(", ", addr.streetAddress(), addr.ward(), addr.state(), addr.city());

        String itemsSection = d.items().stream()
                .map(item -> String.format(
                        VN_LOCALE,
                        "  * %s | Qty: %d | UnitPrice: %,.0f VND",
                        item.productName(),
                        item.quantity(),
                        item.price()
                ))
                .collect(Collectors.joining("\n"));

        return String.format(
                VN_LOCALE,
                RagPromptConstants.ORDER_TOOL_DETAIL_TEMPLATE,
                d.orderNumber(),
                d.status(),
                d.payment().method(),
                d.payment().status(),
                DATE_FORMATTER.format(d.timeline().createdAt()),
                d.pricing().totalAmount(),
                d.pricing().subtotalAmount(),
                d.pricing().shippingFee(),
                d.pricing().taxAmount(),
                addr.fullName(),
                addr.phoneNumber(),
                fullAddress,
                itemsSection
        );
    }

    private String formatOrderSummaries(List<OrderSummaryResponse> orders) {
        StringBuilder sb = new StringBuilder();
        sb.append("FOUND_ORDERS (").append(orders.size()).append("):\n");

        for (OrderSummaryResponse order : orders) {
            sb.append(String.format(
                    VN_LOCALE,
                    RagPromptConstants.ORDER_TOOL_SUMMARY_TEMPLATE,
                    order.orderNumber(),
                    order.status(),
                    order.payment().status(),
                    DATE_FORMATTER.format(order.createdAt()),
                    order.pricing().totalAmount(),
                    order.itemPreview().totalItems(),
                    order.itemPreview().firstItemName()
            ));
        }
        return sb.toString();
    }

}
