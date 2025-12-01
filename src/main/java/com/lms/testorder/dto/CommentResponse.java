package com.lms.testorder.dto;

import lombok.*;
import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentResponse {
    private String commentId;
    private String testOrderId;
    private String testResultId;
    private String commentText;
    private String commentType;
    private Boolean isDeleted;
    private OffsetDateTime createdAt;
    private String createdBy;
    private String createdByName;
}
