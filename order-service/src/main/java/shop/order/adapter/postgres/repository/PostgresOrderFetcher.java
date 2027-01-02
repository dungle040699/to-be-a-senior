package shop.order.adapter.postgres.repository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Repository;

import shop.order.adapter.postgres.mapper.OrderEntityMapper;
import shop.order.domain.model.Order;
import shop.order.domain.port.fetcher.OrderFetcher;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class PostgresOrderFetcher implements OrderFetcher {

    private final OrderEntityRepository orderRepo;

    private final OrderEntityMapper orderEntityMapper;

    @Override
    public Optional<Order> findById(UUID id) {
        return orderRepo.findById(id).map(orderEntityMapper::toDomain);
    }
}
