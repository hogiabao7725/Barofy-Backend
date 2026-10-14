package com.hogiabao7725.barofy.mapper;

import com.hogiabao7725.barofy.dto.address.response.AddressResponse;
import com.hogiabao7725.barofy.dto.order.model.OrderPricing;
import com.hogiabao7725.barofy.dto.order.response.*;
import com.hogiabao7725.barofy.entity.Order;
import com.hogiabao7725.barofy.entity.OrderItem;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "subtotalAmount", source = "subtotalAmount")
    @Mapping(target = "shippingFee", source = "shippingFee")
    @Mapping(target = "taxAmount", source = "taxAmount")
    @Mapping(target = "totalAmount", source = "totalAmount")
    void copyPricing(@MappingTarget Order order, OrderPricing pricing);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "shippingFullName", source = "fullName")
    @Mapping(target = "shippingPhoneNumber", source = "phoneNumber")
    @Mapping(target = "shippingStreetAddress", source = "streetAddress")
    @Mapping(target = "shippingWard", source = "ward")
    @Mapping(target = "shippingState", source = "state")
    @Mapping(target = "shippingCity", source = "city")
    @Mapping(target = "shippingZipCode", source = "zipCode")
    void copyShippingAddress(@MappingTarget Order order, AddressResponse address);

    @Mapping(target = "fullName", source = "shippingFullName")
    @Mapping(target = "phoneNumber", source = "shippingPhoneNumber")
    @Mapping(target = "streetAddress", source = "shippingStreetAddress")
    @Mapping(target = "ward", source = "shippingWard")
    @Mapping(target = "state", source = "shippingState")
    @Mapping(target = "city", source = "shippingCity")
    @Mapping(target = "zipCode", source = "shippingZipCode")
    OrderShippingAddressResponse toShippingAddressResponse(Order order);

    OrderPricingResponse toPricingResponse(Order order);

    @Mapping(target = "method", source = "paymentMethod")
    @Mapping(target = "status", source = "paymentStatus")
    OrderPaymentResponse toPaymentResponse(Order order);

    OrderTimelineResponse toTimelineResponse(Order order);

    @Mapping(target = "productId", source = "item.product.id")
    @Mapping(target = "productImage", source = "imageUrl")
    OrderItemResponse toItemResponse(OrderItem item, String imageUrl);

    @Mapping(target = "id", source = "order.id")
    @Mapping(target = "orderNumber", source = "order.orderNumber")
    @Mapping(target = "status", source = "order.status")
    @Mapping(target = "hasReviewed", source = "hasReviewed")
    @Mapping(target = "items", source = "items")
    @Mapping(target = "shippingAddress", source = "order")
    @Mapping(target = "pricing", source = "order")
    @Mapping(target = "payment", source = "order")
    @Mapping(target = "timeline", source = "order")
    OrderDetailResponse toDetailResponse(Order order, List<OrderItemResponse> items, boolean hasReviewed);

    @Mapping(target = "id", source = "order.id")
    @Mapping(target = "orderNumber", source = "order.orderNumber")
    @Mapping(target = "status", source = "order.status")
    @Mapping(target = "hasReviewed", source = "hasReviewed")
    @Mapping(target = "itemPreview", source = "itemPreview")
    @Mapping(target = "pricing", source = "order")
    @Mapping(target = "payment", source = "order")
    @Mapping(target = "createdAt", source = "order.createdAt")
    @Mapping(target = "updatedAt", source = "order.updatedAt")
    OrderSummaryResponse toSummaryResponse(Order order, OrderItemPreviewResponse itemPreview, boolean hasReviewed);
}