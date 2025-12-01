package com.lms.testorder.entity;

import jakarta.persistence.*;
import lombok.*;
import java.sql.Date;
import java.sql.Timestamp;

@Entity
@Table(name = "reagents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reagent {

    @Id
    @Column(name = "reagent_id", nullable = false)
    private String reagentId;

    @Column(name = "reagent_name", nullable = false)
    private String reagentName;

    @Column(name = "reagent_code", unique = true, nullable = false)
    private String reagentCode;

    @Column(name = "batch_number")
    private String batchNumber;

    @Column(name = "lot_number")
    private String lotNumber;

    @Column(name = "expiry_date")
    private Date expiryDate;

    @Column(name = "manufacturer")
    private String manufacturer;

    @Column(name = "storage_conditions")
    private String storageConditions;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "created_at")
    private Timestamp createdAt;

    @Column(name = "updated_at")
    private Timestamp updatedAt;
}