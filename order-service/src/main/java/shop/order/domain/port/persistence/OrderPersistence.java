package shop.order.domain.port.persistence;

import shop.order.domain.model.Order;

public interface OrderPersistence {

    Order save(Order order);
}
