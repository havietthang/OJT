package com.lms.testorder.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.sql.Timestamp;

@Entity
@Table(name = "test_types")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestType {

    @Id
    @Column(name = "test_type_id", nullable = false)
    private String testTypeId;

    @Column(name = "test_type_name", nullable = false)
    private String testTypeName;

    @Column(name = "test_type_code", nullable = false, unique = true)
    private String testTypeCode;

    @Column(name = "description")
    private String description;

    @Column(name = "reference_range_min")
    private BigDecimal referenceRangeMin;

    @Column(name = "reference_range_max")
    private BigDecimal referenceRangeMax;

    @Column(name = "unit")
    private String unit;

    @Column(name = "normal_range_description")
    private String normalRangeDescription;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "created_at")
    private Timestamp createdAt;

    @Column(name = "updated_at")
    private Timestamp updatedAt;
}
