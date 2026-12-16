package com.ecommerce.repository;

import com.ecommerce.model.Cart;
import com.ecommerce.model.Order;
import com.ecommerce.model.enums.OrderStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface OrderRepository extends Repository<Order, UUID> {
    List<Order> findByCustomerId(UUID customerID);
    List<Order> findByStatus(OrderStatus orderStatus);
    List<Order> findByDateRange(LocalDateTime date1, LocalDateTime date2);
    Map<UUID, Order> getDataSnapshot();
    void restoreData(Map<UUID, Order> data);
}
