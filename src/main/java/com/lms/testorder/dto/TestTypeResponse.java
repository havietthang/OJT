package com.lms.testorder.dto;

import com.lms.testorder.entity.TestType;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TestTypeResponse {
    private String testTypeId;
    private String testTypeName;

    public static TestTypeResponse fromEntity(TestType t) {
        return TestTypeResponse.builder()
                .testTypeId(t.getTestTypeId())
                .testTypeName(t.getTestTypeName())
                .build();
    }
}
