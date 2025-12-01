package com.lms.testorder.service;

import com.lms.testorder.config.CurrentUser;
import com.lms.testorder.dto.TestResultRequest;
import com.lms.testorder.dto.TestResultResponse;
import com.lms.testorder.entity.*;
import com.lms.testorder.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class TestOrderResultService {

    private final TestResultRepository testResultRepository;
    private final TestOrderRepository testOrderRepository;
    private final TestOrderItemRepository testOrderItemRepository;
    private final TestTypeRepository testTypeRepository;

    public TestResultResponse addTestResult(TestResultRequest req) {
        try {
            // ✅ 1. Kiểm tra Order và Item có tồn tại
            TestOrder order = testOrderRepository.findById(req.getTestOrderId())
                    .orElseThrow(() -> new RuntimeException("Test Order not found: " + req.getTestOrderId()));

            TestOrderItem item = testOrderItemRepository.findById(req.getTestOrderItemId())
                    .orElseThrow(() -> new RuntimeException("Test Order Item not found: " + req.getTestOrderItemId()));

            TestType type = testTypeRepository.findById(req.getTestTypeId())
                    .orElseThrow(() -> new RuntimeException("Test Type not found: " + req.getTestTypeId()));

            // ✅ 2. Không bắt buộc Instrument / Reagent phải tồn tại
            Instrument instrument = null;
            if (req.getInstrumentId() != null && !req.getInstrumentId().isEmpty()) {
                instrument = Instrument.builder()
                        .instrumentId(req.getInstrumentId())
                        .build();
            }

            Reagent reagent = null;
            if (req.getReagentId() != null && !req.getReagentId().isEmpty()) {
                reagent = Reagent.builder()
                        .reagentId(req.getReagentId())
                        .build();
            }

            // ✅ 3. Logic xử lý kết quả
            boolean flagged = false;
            String flagReason = null;
            String interpretation = "Within normal range";

            if (req.getResultValue() != null) {
                BigDecimal val = req.getResultValue();
                if (val.compareTo(type.getReferenceRangeMin()) < 0 || val.compareTo(type.getReferenceRangeMax()) > 0) {
                    flagged = true;
                    flagReason = "Out of normal range";
                    interpretation = "Abnormal value detected";
                }
            }

            // ✅ Sinh ID mới TEST RESULT
            String newId = "TR" + java.util.UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 10);

// ✅ Tạo bản ghi TestResult
            TestResult result = TestResult.builder()
                    .testResultId(newId)
                    .testOrder(order)
                    .testOrderItem(item)
                    .testType(type)
                    .instrument(instrument)
                    .reagent(reagent)
                    .resultValue(req.getResultValue())
                    .resultText(req.getResultText())
                    .resultUnit(type.getUnit())
                    .referenceRangeMin(type.getReferenceRangeMin())
                    .referenceRangeMax(type.getReferenceRangeMax())
                    .interpretation(interpretation)
                    .isFlagged(flagged)
                    .flagReason(flagReason)
                    .processedBy(CurrentUser.userId())
                    .processedAt(Timestamp.from(Instant.now()))
                    .build();

// ✅ Save result
            testResultRepository.save(result);


            // ✅ 6. Cập nhật trạng thái item
            item.setStatus("COMPLETED");
            testOrderItemRepository.save(item);

            return TestResultResponse.fromEntity(result);

        } catch (Exception e) {
            e.printStackTrace(); // In log lỗi ra console
            throw new RuntimeException("Error while saving test result: " + e.getMessage());
        }
    }
    public List<TestResultResponse> getResultsByItemId(String testOrderItemId) {
        List<TestResult> results = testResultRepository.findByTestOrderItem_TestOrderItemId(testOrderItemId);
        if (results.isEmpty()) {
            throw new RuntimeException("No test results found for Test Order Item ID: " + testOrderItemId);
        }
        return results.stream()
                .map(TestResultResponse::fromEntity)
                .collect(Collectors.toList());
    }

    // ✅ Lấy tất cả TestResult theo TestOrderId
    public List<TestResultResponse> getResultsByOrderId(String testOrderId) {
        List<TestResult> results = testResultRepository.findByTestOrder_TestOrderId(testOrderId);
        if (results.isEmpty()) {
            throw new RuntimeException("No test results found for Test Order ID: " + testOrderId);
        }

        return results.stream()
                .map(TestResultResponse::fromEntity)
                .collect(Collectors.toList());
    }
    // ✅ UPDATE
    public TestResultResponse updateTestResult(String id, TestResultRequest req) {
        TestResult result = testResultRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Test Result not found: " + id));

        result.setResultValue(req.getResultValue());
        result.setResultText(req.getResultText());
        result.setInterpretation(req.getInterpretation());
        result.setFlagReason(req.getFlagReason());
        result.setIsFlagged(req.getIsFlagged());
        result.setFlagType(req.getFlagType());
        result.setQualityControlStatus(req.getQualityControlStatus());
        result.setProcessedAt(Timestamp.from(Instant.now()));
        result.setReviewedBy(CurrentUser.userId());

        testResultRepository.save(result);
        return TestResultResponse.fromEntity(result);
    }

    // ✅ DELETE
    public void deleteTestResult(String id) {
        if (!testResultRepository.existsById(id)) {
            throw new RuntimeException("Test Result not found: " + id);
        }
        testResultRepository.deleteById(id);
    }
}
