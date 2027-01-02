package shop.order.adapter.rest.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import shop.order.adapter.rest.dto.OrderRequest;
import shop.order.adapter.rest.dto.OrderResponse;
import shop.order.domain.model.Order;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrderRestMapper {

    Order toDomain(OrderRequest request);

    OrderResponse toResponse(Order order);
}
