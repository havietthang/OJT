package com.lms.testorder.dto;

import lombok.Data;
import java.util.List;


@Data
public class TestOrderUpdateRequest {
    private String status;
    private String priority;
    private String clinicalNotes;
    private List<String> testTypes; // ⬅ THÊM DÒNG NÀY
}
