package com.hogiabao7725.barofy.dto.order.model;

import com.hogiabao7725.barofy.enums.OrderStatus;

public interface OrderStatusCount {

    OrderStatus getStatus();

    Long getCount();
}
