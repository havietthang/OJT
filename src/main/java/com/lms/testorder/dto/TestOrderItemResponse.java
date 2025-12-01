package com.lms.testorder.dto;

import com.lms.testorder.entity.TestOrderItem;
import lombok.Data;
import lombok.Builder;

@Data
@Builder
public class TestOrderItemResponse {
    private String testOrderItemId;
    private String testTypeId;
    private String testTypeName;
    private String status;
    private String specialInstructions;


}
