package shop.order.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import shop.order.domain.port.fetcher.OrderFetcher;
import shop.order.domain.port.persistence.OrderPersistence;
import shop.order.domain.service.OrderService;
import shop.order.domain.service.impl.OrderServiceImpl;

@Configuration
public class OrderConfig {

    @Bean
    public OrderService orderService(OrderFetcher orderFetcher, OrderPersistence orderPersistence) {
        return new OrderServiceImpl(orderFetcher, orderPersistence);
    }
}
