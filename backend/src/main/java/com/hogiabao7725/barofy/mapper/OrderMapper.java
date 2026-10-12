package com.hogiabao7725.barofy.mapper;

import com.hogiabao7725.barofy.dto.address.response.AddressResponse;
import com.hogiabao7725.barofy.dto.order.response.AdminOrderDetailResponse;
import com.hogiabao7725.barofy.dto.order.response.AdminOrderSummaryResponse;
import com.hogiabao7725.barofy.dto.order.response.OrderDetailResponse;
import com.hogiabao7725.barofy.dto.order.response.OrderItemResponse;
import com.hogiabao7725.barofy.dto.order.response.OrderShippingAddressResponse;
import com.hogiabao7725.barofy.dto.order.response.OrderSummaryResponse;
import com.hogiabao7725.barofy.dto.order.response.OrderCustomerResponse;
import com.hogiabao7725.barofy.entity.Order;
import com.hogiabao7725.barofy.entity.OrderItem;
import com.hogiabao7725.barofy.entity.User;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "fullName", source = "shippingFullName")
    @Mapping(target = "phoneNumber", source = "shippingPhoneNumber")
    @Mapping(target = "streetAddress", source = "shippingStreetAddress")
    @Mapping(target = "ward", source = "shippingWard")
    @Mapping(target = "state", source = "shippingState")
    @Mapping(target = "city", source = "shippingCity")
    @Mapping(target = "zipCode", source = "shippingZipCode")
    OrderShippingAddressResponse toShippingAddressResponse(Order order);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "shippingFullName", source = "fullName")
    @Mapping(target = "shippingPhoneNumber", source = "phoneNumber")
    @Mapping(target = "shippingStreetAddress", source = "streetAddress")
    @Mapping(target = "shippingWard", source = "ward")
    @Mapping(target = "shippingState", source = "state")
    @Mapping(target = "shippingCity", source = "city")
    @Mapping(target = "shippingZipCode", source = "zipCode")
    void copyShippingAddress(@MappingTarget Order order, AddressResponse address);

    @Mapping(target = "productId", source = "item.product.id")
    @Mapping(target = "productImage", source = "imageUrl")
    OrderItemResponse toItemResponse(OrderItem item, String imageUrl);

    OrderDetailResponse toDetailResponse(
            Order order,
            OrderShippingAddressResponse shippingAddress,
            List<OrderItemResponse> items,
            boolean hasReviewed
    );

    @Mapping(target = "id", source = "order.id")
    @Mapping(target = "orderNumber", source = "order.orderNumber")
    @Mapping(target = "status", source = "order.status")
    @Mapping(target = "paymentMethod", source = "order.paymentMethod")
    @Mapping(target = "paymentStatus", source = "order.paymentStatus")
    @Mapping(target = "totalAmount", source = "order.totalAmount")
    @Mapping(target = "createdAt", source = "order.createdAt")
    @Mapping(target = "totalItems", source = "totalItems")
    @Mapping(target = "firstItemImage", source = "firstItemImage")
    @Mapping(target = "firstItemName", source = "firstItemName")
    @Mapping(target = "hasReviewed", source = "hasReviewed")
    OrderSummaryResponse toSummaryResponse(
            Order order,
            int totalItems,
            String firstItemImage,
            String firstItemName,
            boolean hasReviewed
    );

    @Mapping(target = "id", source = "order.id")
    @Mapping(target = "orderNumber", source = "order.orderNumber")
    @Mapping(target = "customer", source = "customer")
    @Mapping(target = "status", source = "order.status")
    @Mapping(target = "paymentMethod", source = "order.paymentMethod")
    @Mapping(target = "paymentStatus", source = "order.paymentStatus")
    @Mapping(target = "totalAmount", source = "order.totalAmount")
    @Mapping(target = "totalItems", source = "totalItems")
    @Mapping(target = "firstItemName", source = "firstItemName")
    @Mapping(target = "firstItemImage", source = "firstItemImage")
    @Mapping(target = "createdAt", source = "order.createdAt")
    AdminOrderSummaryResponse toAdminSummaryResponse(
            Order order,
            OrderCustomerResponse customer,
            int totalItems,
            String firstItemName,
            String firstItemImage
    );

    OrderCustomerResponse toCustomerResponse(User user);

    @Mapping(target = "id", source = "order.id")
    AdminOrderDetailResponse toAdminDetailResponse(
            Order order,
            OrderCustomerResponse customer,
            OrderShippingAddressResponse shippingAddress,
            List<OrderItemResponse> items
    );
}
