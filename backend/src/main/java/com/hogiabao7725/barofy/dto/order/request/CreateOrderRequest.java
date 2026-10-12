package com.hogiabao7725.barofy.dto.order.request;

import com.hogiabao7725.barofy.enums.PaymentMethod;
import com.hogiabao7725.barofy.util.StringNormalizer;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CreateOrderRequest(
        @NotBlank(message = "Shipping address ID must not be blank")
        String addressId,

        @NotNull(message = "Payment method is required")
        PaymentMethod paymentMethod,

        @NotEmpty(message = "Cart item IDs must not be empty")
        List<@NotBlank(message = "Cart item ID must not be blank") String> cartItemIds
) {
    public CreateOrderRequest {
        addressId = StringNormalizer.trimToNull(addressId);
        if (cartItemIds != null) {
            cartItemIds = cartItemIds.stream().map(StringNormalizer::trimToNull).toList();
        }
    }
}
