package shop.order.domain.service.impl;

import lombok.RequiredArgsConstructor;

import shop.order.domain.exception.OrderNotFoundException;
import shop.order.domain.model.Order;
import shop.order.domain.port.fetcher.OrderFetcher;
import shop.order.domain.port.persistence.OrderPersistence;
import shop.order.domain.service.OrderService;

import java.util.UUID;

@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderFetcher orderFetcher;
    private final OrderPersistence orderPersistence;

    @Override
    public Order placeOrder(Order order) {
        var placedOrder = Order.place(order.productId());
        return orderPersistence.save(placedOrder);
    }

    @Override
    public Order getOrder(UUID orderId) {
        return orderFetcher.findById(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));
    }
}
