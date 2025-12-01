package com.lms.testorder.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TestResultRequest {
    private String testOrderId;
    private String testOrderItemId;
    private String testTypeId;
    private BigDecimal resultValue;
    private String resultText;
    private String instrumentId;
    private String reagentId;

    private String resultUnit;
    private BigDecimal referenceRangeMin;
    private BigDecimal referenceRangeMax;
    private String interpretation;
    private Boolean isFlagged;
    private String flagType;
    private String flagReason;
    private String qualityControlStatus;
}
