package shop.order.adapter.postgres.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import shop.order.adapter.postgres.entity.OrderEntity;

import java.util.UUID;

public interface OrderEntityRepository extends JpaRepository<OrderEntity, UUID> {}
