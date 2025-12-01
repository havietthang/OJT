package com.lms.testorder.dto;

import lombok.Data;

@Data
public class TestOrderCreateRequest {
    private String patientMedicalRecordId;
    private String priority; // NORMAL, HIGH, etc.
    private String clinicalNotes;
    private java.util.List<TestOrderItemRequest> items;

}
