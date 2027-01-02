package shop.order.adapter.postgres.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import shop.order.adapter.postgres.entity.OrderEntity;
import shop.order.domain.model.Order;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrderEntityMapper {

    OrderEntity toEntity(Order order);

    Order toDomain(OrderEntity entity);
}
