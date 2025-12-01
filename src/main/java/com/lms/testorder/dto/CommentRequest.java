package com.lms.testorder.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentRequest {
    private String testOrderId;
    private String testResultId;
    private String commentText;
    private String commentType;
    private String createdBy;
}
