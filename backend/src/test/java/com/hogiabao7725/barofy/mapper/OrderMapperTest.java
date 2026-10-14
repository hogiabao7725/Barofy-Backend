package com.hogiabao7725.barofy.mapper;

import com.hogiabao7725.barofy.dto.address.response.AddressResponse;
import com.hogiabao7725.barofy.dto.order.model.OrderPricing;
import com.hogiabao7725.barofy.dto.order.response.*;
import com.hogiabao7725.barofy.entity.Order;
import com.hogiabao7725.barofy.entity.OrderItem;
import com.hogiabao7725.barofy.entity.Product;
import com.hogiabao7725.barofy.enums.OrderStatus;
import com.hogiabao7725.barofy.enums.PaymentMethod;
import com.hogiabao7725.barofy.enums.PaymentStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class OrderMapperTest {

    private final OrderMapper orderMapper = Mappers.getMapper(OrderMapper.class);

    @Nested
    @DisplayName("toDetailResponse() - Section-Based Assembly")
    class ToDetailResponseTests {

        @Test
        @DisplayName("Should assemble all 7 sections accurately from Order, items, and hasReviewed")
        void toDetailResponse_ShouldMapAllSectionsCorrectly() {
            // Arrange
            UUID orderId = UUID.randomUUID();
            Instant now = Instant.now();

            Order order = Order.builder()
                    .id(orderId)
                    .orderNumber("ORD-20261014-ABCDEF")
                    .status(OrderStatus.CONFIRMED)
                    .paymentMethod(PaymentMethod.STRIPE)
                    .paymentStatus(PaymentStatus.PAID)
                    .subtotalAmount(new BigDecimal("2000000"))
                    .shippingFee(BigDecimal.ZERO)
                    .taxAmount(new BigDecimal("140000"))
                    .totalAmount(new BigDecimal("2140000"))
                    .shippingFullName("Hồ Gia Bảo")
                    .shippingPhoneNumber("+84901234567")
                    .shippingStreetAddress("123 Nguyễn Huệ")
                    .shippingWard("Phường Bến Nghé")
                    .shippingState("Quận 1")
                    .shippingCity("TP.HCM")
                    .shippingZipCode("70000")
                    .confirmedAt(now)
                    .build();

            UUID itemId = UUID.randomUUID();
            UUID productId = UUID.randomUUID();
            OrderItemResponse itemResponse = new OrderItemResponse(
                    itemId,
                    productId,
                    "Tai nghe không dây",
                    new BigDecimal("1000000"),
                    2,
                    new BigDecimal("2000000"),
                    "https://cdn.example.com/headphones.jpg"
            );

            // Act
            OrderDetailResponse response = orderMapper.toDetailResponse(order, List.of(itemResponse), false);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.id()).isEqualTo(orderId);
            assertThat(response.orderNumber()).isEqualTo("ORD-20261014-ABCDEF");
            assertThat(response.status()).isEqualTo(OrderStatus.CONFIRMED);
            assertThat(response.hasReviewed()).isFalse();

            // 1. Shipping Address Section
            OrderShippingAddressResponse addressSection = response.shippingAddress();
            assertThat(addressSection).isNotNull();
            assertThat(addressSection.fullName()).isEqualTo("Hồ Gia Bảo");
            assertThat(addressSection.phoneNumber()).isEqualTo("+84901234567");
            assertThat(addressSection.streetAddress()).isEqualTo("123 Nguyễn Huệ");
            assertThat(addressSection.ward()).isEqualTo("Phường Bến Nghé");
            assertThat(addressSection.state()).isEqualTo("Quận 1");
            assertThat(addressSection.city()).isEqualTo("TP.HCM");
            assertThat(addressSection.zipCode()).isEqualTo("70000");

            // 2. Pricing Section
            OrderPricingResponse pricingSection = response.pricing();
            assertThat(pricingSection).isNotNull();
            assertThat(pricingSection.subtotalAmount()).isEqualByComparingTo("2000000");
            assertThat(pricingSection.shippingFee()).isEqualByComparingTo("0");
            assertThat(pricingSection.taxAmount()).isEqualByComparingTo("140000");
            assertThat(pricingSection.totalAmount()).isEqualByComparingTo("2140000");

            // 3. Payment Section
            OrderPaymentResponse paymentSection = response.payment();
            assertThat(paymentSection).isNotNull();
            assertThat(paymentSection.method()).isEqualTo(PaymentMethod.STRIPE);
            assertThat(paymentSection.status()).isEqualTo(PaymentStatus.PAID);

            // 4. Timeline Section
            OrderTimelineResponse timelineSection = response.timeline();
            assertThat(timelineSection).isNotNull();
            assertThat(timelineSection.confirmedAt()).isEqualTo(now);
            assertThat(timelineSection.shippedAt()).isNull();

            // 5. Items Section
            assertThat(response.items()).hasSize(1);
            assertThat(response.items().getFirst()).isEqualTo(itemResponse);
        }

        @Test
        @DisplayName("Should return null when order is null and items is null")
        void toDetailResponse_WhenNull_ShouldReturnNull() {
            OrderDetailResponse response = orderMapper.toDetailResponse(null, null, false);
            assertThat(response).isNull();
        }
    }

    @Nested
    @DisplayName("copyPricing() & copyShippingAddress()")
    class MutationHelperTests {

        @Test
        @DisplayName("Should copy financial fields from OrderPricing to Order entity")
        void copyPricing_ShouldMapFieldsProperly() {
            Order order = new Order();
            OrderPricing pricing = new OrderPricing(
                    new BigDecimal("1000000"),
                    new BigDecimal("15000"),
                    new BigDecimal("70000"),
                    new BigDecimal("1085000")
            );

            orderMapper.copyPricing(order, pricing);

            assertThat(order.getSubtotalAmount()).isEqualByComparingTo("1000000");
            assertThat(order.getShippingFee()).isEqualByComparingTo("15000");
            assertThat(order.getTaxAmount()).isEqualByComparingTo("70000");
            assertThat(order.getTotalAmount()).isEqualByComparingTo("1085000");
        }

        @Test
        @DisplayName("Should copy address fields from AddressResponse to Order entity")
        void copyShippingAddress_ShouldMapFieldsProperly() {
            Order order = new Order();
            AddressResponse address = new AddressResponse(
                    UUID.randomUUID(),
                    "Nhà riêng",
                    "Nguyễn Văn A",
                    "+84912345678",
                    "456 Lê Lợi",
                    "Phường Bến Thành",
                    "Quận 1",
                    "TP.HCM",
                    "70001",
                    true,
                    Instant.now(),
                    Instant.now()
            );

            orderMapper.copyShippingAddress(order, address);

            assertThat(order.getShippingFullName()).isEqualTo("Nguyễn Văn A");
            assertThat(order.getShippingPhoneNumber()).isEqualTo("+84912345678");
            assertThat(order.getShippingStreetAddress()).isEqualTo("456 Lê Lợi");
            assertThat(order.getShippingWard()).isEqualTo("Phường Bến Thành");
            assertThat(order.getShippingState()).isEqualTo("Quận 1");
            assertThat(order.getShippingCity()).isEqualTo("TP.HCM");
            assertThat(order.getShippingZipCode()).isEqualTo("70001");
        }
    }

    @Nested
    @DisplayName("toItemResponse()")
    class ToItemResponseTests {

        @Test
        @DisplayName("Should map OrderItem and resolved image URL to OrderItemResponse")
        void toItemResponse_ShouldMapFieldsProperly() {
            UUID productId = UUID.randomUUID();
            UUID itemId = UUID.randomUUID();

            Product product = Product.builder().id(productId).build();
            OrderItem item = OrderItem.builder()
                    .id(itemId)
                    .product(product)
                    .productName("Sản phẩm mẫu")
                    .price(new BigDecimal("500000"))
                    .quantity(3)
                    .subtotal(new BigDecimal("1500000"))
                    .build();

            String imageUrl = "https://cdn.example.com/sample.jpg";

            OrderItemResponse response = orderMapper.toItemResponse(item, imageUrl);

            assertThat(response).isNotNull();
            assertThat(response.id()).isEqualTo(itemId);
            assertThat(response.productId()).isEqualTo(productId);
            assertThat(response.productName()).isEqualTo("Sản phẩm mẫu");
            assertThat(response.price()).isEqualByComparingTo("500000");
            assertThat(response.quantity()).isEqualTo(3);
            assertThat(response.subtotal()).isEqualByComparingTo("1500000");
            assertThat(response.productImage()).isEqualTo(imageUrl);
        }
    }

    @Nested
    @DisplayName("toSummaryResponse()")
    class ToSummaryResponseTests {

        @Test
        @DisplayName("Should map Order and OrderItemPreviewResponse to OrderSummaryResponse")
        void toSummaryResponse_ShouldMapFieldsProperly() {
            UUID orderId = UUID.randomUUID();
            Order order = Order.builder()
                    .id(orderId)
                    .orderNumber("ORD-20261014-ABCDEF")
                    .status(OrderStatus.CONFIRMED)
                    .paymentMethod(PaymentMethod.STRIPE)
                    .paymentStatus(PaymentStatus.PAID)
                    .subtotalAmount(new BigDecimal("1000000"))
                    .shippingFee(new BigDecimal("15000"))
                    .taxAmount(new BigDecimal("70000"))
                    .totalAmount(new BigDecimal("1085000"))
                    .build();

            OrderItemPreviewResponse itemPreview = new OrderItemPreviewResponse(
                    2,
                    "Tai nghe Bluetooth",
                    "https://cdn.example.com/headphones.jpg"
            );

            OrderSummaryResponse response = orderMapper.toSummaryResponse(order, itemPreview, false);

            assertThat(response).isNotNull();
            assertThat(response.id()).isEqualTo(orderId);
            assertThat(response.orderNumber()).isEqualTo("ORD-20261014-ABCDEF");
            assertThat(response.status()).isEqualTo(OrderStatus.CONFIRMED);
            assertThat(response.hasReviewed()).isFalse();

            // Preview Section
            assertThat(response.itemPreview()).isNotNull();
            assertThat(response.itemPreview().totalItems()).isEqualTo(2);
            assertThat(response.itemPreview().firstItemName()).isEqualTo("Tai nghe Bluetooth");
            assertThat(response.itemPreview().firstItemImage()).isEqualTo("https://cdn.example.com/headphones.jpg");

            // Pricing Section
            assertThat(response.pricing()).isNotNull();
            assertThat(response.pricing().subtotalAmount()).isEqualByComparingTo("1000000");
            assertThat(response.pricing().shippingFee()).isEqualByComparingTo("15000");
            assertThat(response.pricing().taxAmount()).isEqualByComparingTo("70000");
            assertThat(response.pricing().totalAmount()).isEqualByComparingTo("1085000");

            // Payment Section
            assertThat(response.payment()).isNotNull();
            assertThat(response.payment().method()).isEqualTo(PaymentMethod.STRIPE);
            assertThat(response.payment().status()).isEqualTo(PaymentStatus.PAID);
        }
    }
}
