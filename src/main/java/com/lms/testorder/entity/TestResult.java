package com.lms.testorder.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.sql.Timestamp;

@Entity
@Table(name = "test_results")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestResult {

    @Id
    @Column(name = "test_result_id")
    private String testResultId; // VARCHAR, DB sẽ tự generate qua trigger


    // 🔗 Liên kết với TestOrder
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_order_id", nullable = false)
    private TestOrder testOrder;

    // 🔗 Liên kết với TestOrderItem
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_order_item_id", nullable = false)
    private TestOrderItem testOrderItem;

    // 🔗 Liên kết với TestType
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_type_id", nullable = false)
    private TestType testType;

    // 🔗 Liên kết với Instrument (nullable)
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "instrument_id")
    private Instrument instrument;

    // 🔗 Liên kết với Reagent (nullable)
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "reagent_id")
    private Reagent reagent;

    // 🧮 Dữ liệu kết quả
    @Column(name = "result_value")
    private BigDecimal resultValue;

    @Column(name = "result_text")
    private String resultText;

    @Column(name = "result_unit")
    private String resultUnit;

    @Column(name = "reference_range_min")
    private BigDecimal referenceRangeMin;

    @Column(name = "reference_range_max")
    private BigDecimal referenceRangeMax;

    @Column(name = "interpretation")
    private String interpretation;

    // 🚩 Flag cảnh báo
    @Column(name = "is_flagged", nullable = false)
    private Boolean isFlagged = false;

    @Column(name = "flag_type")
    private String flagType;

    @Column(name = "flag_reason")
    private String flagReason;

    @Column(name = "quality_control_status")
    private String qualityControlStatus;

    @Column(name = "error_messages")
    private String errorMessages;

    @Column(name = "warning_messages")
    private String warningMessages;

    @Column(name = "raw_hl7_data")
    private String rawHl7Data;

    // 👩‍🔬 Thông tin xử lý
    @Column(name = "processed_at")
    private Timestamp processedAt;

    @Column(name = "processed_by")
    private String processedBy;

    @Column(name = "reviewed_at")
    private Timestamp reviewedAt;

    @Column(name = "reviewed_by")
    private String reviewedBy;

    // 🧾 Phiên bản kết quả
    @Version
    @Column(name = "version_number", nullable = false)
    private Integer versionNumber = 1;

    @PrePersist
    public void prePersist() {
        if (versionNumber == null) {
            versionNumber = 1;
        }
    }
}
