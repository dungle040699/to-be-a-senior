package shop.order.adapter.postgres.entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import shop.order.domain.model.Status;

import java.util.UUID;

@Entity
@Table(name = "orders")
@NoArgsConstructor
@Getter
@Setter
public class OrderEntity {

    @Id private UUID id;

    private UUID productId;

    @Enumerated(EnumType.STRING)
    private Status status;
}
