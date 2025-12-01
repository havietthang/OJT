package com.lms.testorder.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;


@Entity
@Table(name = "test_order_items")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestOrderItem {

    @Id
    @Column(name = "test_order_item_id")
    private String testOrderItemId = UUID.randomUUID().toString();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_order_id", nullable = false)
    @JsonBackReference
    private TestOrder testOrder;


    @Column(name = "test_type_id", nullable = false)
    private String testTypeId;

    @Column(name = "status", nullable = false)
    private String status = "PENDING";

    @Column(name = "special_instructions")
    private String specialInstructions;

    @Column(name = "created_at")
    private OffsetDateTime createdAt = OffsetDateTime.now();
}
