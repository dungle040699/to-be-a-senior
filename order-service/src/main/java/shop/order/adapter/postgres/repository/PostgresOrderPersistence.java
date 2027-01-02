package shop.order.adapter.postgres.repository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Repository;

import shop.order.adapter.postgres.mapper.OrderEntityMapper;
import shop.order.domain.model.Order;
import shop.order.domain.port.persistence.OrderPersistence;

@Repository
@RequiredArgsConstructor
public class PostgresOrderPersistence implements OrderPersistence {

    private final OrderEntityRepository orderRepo;

    private final OrderEntityMapper orderEntityMapper;

    @Override
    public Order save(Order order) {
        var entity = orderEntityMapper.toEntity(order);
        var saved = orderRepo.save(entity);
        return orderEntityMapper.toDomain(saved);
    }
}
