package com.lms.testorder.service;

import com.lms.testorder.dto.CommentRequest;
import com.lms.testorder.dto.CommentResponse;
import java.util.List;

public interface CommentService {
    CommentResponse createComment(CommentRequest request);
    CommentResponse updateComment(String id, CommentRequest request);
    void deleteComment(String id);
    List<CommentResponse> getCommentsByTestOrderId(String testOrderId);
    List<CommentResponse> getCommentsByTestResultId(String testResultId);
}
