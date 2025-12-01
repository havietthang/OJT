package com.lms.testorder.dto;

import com.lms.testorder.entity.TestOrder;
import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.stream.Collectors;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.OffsetDateTime;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TestOrderResponse {
    private String testOrderId;
    private String orderNumber;
    private String patientName;
    private String createdByName;
    private String status;
    private String priority;
    private String clinicalNotes;
    private String createdBy;
    private OffsetDateTime createdAt;

    private List<TestOrderItemResponse> items;

    private List<String> testTypes;


}
