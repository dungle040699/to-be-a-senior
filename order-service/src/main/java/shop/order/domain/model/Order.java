package shop.order.domain.model;

import lombok.AccessLevel;
import lombok.Builder;

import java.util.Objects;
import java.util.UUID;

@Builder(access = AccessLevel.PRIVATE)
public record Order(UUID id, UUID productId, Status status) {

    public Order {
        Objects.requireNonNull(id, "id is required");
        Objects.requireNonNull(productId, "productId is required");
        Objects.requireNonNull(status, "status is required");
    }

    public static Order place(UUID productId) {
        return Order.builder().id(UUID.randomUUID()).productId(productId).status(Status.PENDING).build();
    }
}
