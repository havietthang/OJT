package com.lms.testorder.dto;

import lombok.Data;

@Data
public class TestOrderItemRequest {
    private String testTypeId;
    private String status; // có thể null, mặc định "PENDING"
    private String specialInstructions;
}
