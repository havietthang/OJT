package com.lms.testorder.controller;

import com.lms.testorder.dto.TestResultRequest;
import com.lms.testorder.dto.TestResultResponse;
import com.lms.testorder.service.TestOrderResultService;
import com.lms.testorder.config.AuthUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/test-results")
@RequiredArgsConstructor
public class TestResultController {

    private final TestOrderResultService testOrderResultService;

    // ============================
    // 🟢 ADD TEST RESULT
    // privilege: REVIEW_TEST_ORDER
    // ============================
    @PostMapping
    public ResponseEntity<TestResultResponse> addResult(@RequestBody TestResultRequest request) {
        if (!AuthUtils.hasPrivilege("REVIEW_TEST_ORDER")) {
            return ResponseEntity.status(403).body(null);
        }

        TestResultResponse res = testOrderResultService.addTestResult(request);
        return ResponseEntity.ok(res);
    }

    // ============================
    // 🟡 GET RESULTS BY TEST ORDER ITEM ID
    // privilege: REVIEW_TEST_ORDER
    // ============================
    @GetMapping("/item/{testOrderItemId}")
    public ResponseEntity<List<TestResultResponse>> getResultsByItemId(@PathVariable String testOrderItemId) {
        if (!AuthUtils.hasPrivilege("REVIEW_TEST_ORDER")) {
            return ResponseEntity.status(403).body(null);
        }

        return ResponseEntity.ok(testOrderResultService.getResultsByItemId(testOrderItemId));
    }

    // ============================
    // 🔵 GET RESULTS BY TEST ORDER ID
    // privilege: REVIEW_TEST_ORDER
    // ============================
    @GetMapping("/order/{testOrderId}")
    public ResponseEntity<List<TestResultResponse>> getResultsByOrderId(@PathVariable String testOrderId) {
        if (!AuthUtils.hasPrivilege("REVIEW_TEST_ORDER")) {
            return ResponseEntity.status(403).body(null);
        }

        return ResponseEntity.ok(testOrderResultService.getResultsByOrderId(testOrderId));
    }

    // ============================
    // 🟠 UPDATE TEST RESULT
    // privilege: REVIEW_TEST_ORDER
    // ============================
    @PutMapping("/{id}")
    public ResponseEntity<TestResultResponse> updateResult(
            @PathVariable String id,
            @RequestBody TestResultRequest request) {
        if (!AuthUtils.hasPrivilege("REVIEW_TEST_ORDER")) {
            return ResponseEntity.status(403).body(null);
        }

        return ResponseEntity.ok(testOrderResultService.updateTestResult(id, request));
    }

    // ============================
    // 🔴 DELETE TEST RESULT
    // privilege: REVIEW_TEST_ORDER
    // ============================
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResult(@PathVariable String id) {
        if (!AuthUtils.hasPrivilege("REVIEW_TEST_ORDER")) {
            return ResponseEntity.status(403).build();
        }

        testOrderResultService.deleteTestResult(id);
        return ResponseEntity.noContent().build();
    }
}
