package com.lms.testorder.controller;

import com.lms.testorder.dto.*;
import com.lms.testorder.service.TestOrderService;
import com.lms.testorder.config.AuthUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/test-orders")
@RequiredArgsConstructor
public class TestOrderController {

    private final TestOrderService service;

    // ============================
    // 🔍 GET ALL ORDERS
    // privilege: REVIEW_TEST_ORDER
    // ============================
    @GetMapping
    public ResponseEntity<List<TestOrderResponse>> getAllOrders() {

        if (!AuthUtils.hasPrivilege("REVIEW_TEST_ORDER")) {
            return ResponseEntity.status(403).body(null);
        }

        return ResponseEntity.ok(service.getAllOrders());
    }


    // ============================
    // 🔍 GET ORDERS BY MEDICAL RECORD
    // privilege: REVIEW_TEST_ORDER
    // ============================
    @GetMapping("/by-record/{recordId}")
    public ResponseEntity<?> getOrdersByRecord(
            @PathVariable String recordId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {

        if (!AuthUtils.hasPrivilege("REVIEW_TEST_ORDER")) {
            return ResponseEntity.status(403).body(null);
        }

        // Nếu có page và size thì trả về phân trang, ngược lại trả về tất cả
        if (page != null && size != null) {
            return ResponseEntity.ok(service.getOrdersByMedicalRecordIdPaged(recordId, page, size));
        }

        return ResponseEntity.ok(service.getOrdersByMedicalRecordId(recordId));
    }


    // ============================
    // 🔍 GET ONE ORDER
    // ============================
    @GetMapping("/{id}")
    public ResponseEntity<TestOrderResponse> getOrderById(@PathVariable String id) {

        if (!AuthUtils.hasPrivilege("CREATE_TEST_ORDER") &&
                !AuthUtils.hasPrivilege("MODIFY_TEST_ORDER") &&
                !AuthUtils.hasPrivilege("DELETE_TEST_ORDER")) {
            return ResponseEntity.status(403).body(null);
        }

        return ResponseEntity.ok(service.getOrderById(id));
    }


    // ============================
    // 🟢 CREATE ORDER
    // privilege: CREATE_TEST_ORDER
    // ============================
    @PostMapping
    public ResponseEntity<TestOrderResponse> createOrder(@RequestBody TestOrderCreateRequest request) {

        if (!AuthUtils.hasPrivilege("CREATE_TEST_ORDER")) {
            return ResponseEntity.status(403).body(null);
        }

        return ResponseEntity.ok(service.createOrder(request));
    }


    // ============================
    // 🟡 UPDATE ORDER
    // privilege: MODIFY_TEST_ORDER
    // ============================
    @PutMapping("/{id}")
    public ResponseEntity<TestOrderResponse> updateOrder(@PathVariable String id,
                                                         @RequestBody TestOrderUpdateRequest request) {

        if (!AuthUtils.hasPrivilege("MODIFY_TEST_ORDER")) {
            return ResponseEntity.status(403).body(null);
        }

        return ResponseEntity.ok(service.updateOrder(id, request));
    }


    // ============================
    // 🔴 DELETE ORDER
    // privilege: DELETE_TEST_ORDER
    // ============================
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable String id) {

        if (!AuthUtils.hasPrivilege("DELETE_TEST_ORDER")) {
            return ResponseEntity.status(403).build();
        }

        service.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }
}
