package shop.order.domain.service;

import shop.order.domain.model.Order;

import java.util.UUID;

public interface OrderService {

    Order placeOrder(Order order);

    Order getOrder(UUID orderId);
}
