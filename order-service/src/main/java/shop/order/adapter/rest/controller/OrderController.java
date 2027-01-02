package shop.order.adapter.rest.controller;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import shop.order.adapter.rest.dto.OrderRequest;
import shop.order.adapter.rest.dto.OrderResponse;
import shop.order.adapter.rest.mapper.OrderRestMapper;
import shop.order.domain.service.OrderService;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    private final OrderRestMapper orderRestMapper;

    @GetMapping("/{id}")
    public OrderResponse getOrder(@PathVariable UUID id) {
        var order = orderService.getOrder(id);
        return orderRestMapper.toResponse(order);
    }

    @PostMapping
    public OrderResponse placeOrder(@RequestBody OrderRequest request) {
        var order = orderRestMapper.toDomain(request);
        return orderRestMapper.toResponse(orderService.placeOrder(order));
    }
}
