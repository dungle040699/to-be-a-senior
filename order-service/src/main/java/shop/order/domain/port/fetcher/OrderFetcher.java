package shop.order.domain.port.fetcher;

import shop.order.domain.model.Order;

import java.util.Optional;
import java.util.UUID;

public interface OrderFetcher {

    Optional<Order> findById(UUID id);
}
