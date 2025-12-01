package com.lms.testorder.controller;

import com.lms.testorder.dto.UpdateStatusRequest;
import com.lms.testorder.entity.TestOrderItem;
import com.lms.testorder.service.TestOrderItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test-order-items")
@RequiredArgsConstructor
public class TestOrderItemController {

    private final TestOrderItemService service;

    @PutMapping("/{itemId}/status")
    public ResponseEntity<TestOrderItem> updateStatus(
            @PathVariable String itemId,
            @RequestBody UpdateStatusRequest request
    ) {
        return ResponseEntity.ok(service.updateStatus(itemId, request.getStatus()));
    }
}
