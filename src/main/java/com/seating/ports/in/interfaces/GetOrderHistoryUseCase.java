package com.seating.ports.in.interfaces;

import com.seating.adapters.out.dto.order.OrderHistoryDto;
import com.seating.ports.in.query.OrderHistoryQuery;
import org.springframework.data.domain.Page;

public interface GetOrderHistoryUseCase {
    Page<OrderHistoryDto> getOrderHistory(OrderHistoryQuery query);
}