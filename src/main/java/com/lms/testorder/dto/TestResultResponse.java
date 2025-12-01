package com.lms.testorder.dto;

import com.lms.testorder.entity.TestResult;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.sql.Timestamp;

@Data
@Builder
public class TestResultResponse {
    private String testResultId;
    private String testOrderId;
    private String testOrderItemId;
    private String testTypeName;
    private BigDecimal resultValue;
    private String resultUnit;
    private String interpretation;
    private String flagStatus;
    private Timestamp processedAt;

    public static TestResultResponse fromEntity(TestResult result) {
        return TestResultResponse.builder()
                .testResultId(result.getTestResultId())
                .testOrderId(result.getTestOrder().getTestOrderId())
                .testOrderItemId(result.getTestOrderItem().getTestOrderItemId())
                .testTypeName(result.getTestType().getTestTypeName())
                .resultValue(result.getResultValue())
                .resultUnit(result.getResultUnit())
                .interpretation(result.getInterpretation())
                .flagStatus(Boolean.TRUE.equals(result.getIsFlagged()) ? "FLAGGED" : "NORMAL")
                .processedAt(result.getProcessedAt())
                .build();
    }
}
