package com.lms.testorder.service.impl;

import com.lms.testorder.config.CurrentUser;
import com.lms.testorder.dto.*;
import com.lms.testorder.entity.*;
import com.lms.testorder.repository.*;
import com.lms.testorder.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.stereotype.Service;
import java.util.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
@Transactional
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final TestOrderRepository testOrderRepository;
    private final TestResultRepository testResultRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public CommentResponse createComment(CommentRequest request) {
        Comment comment = new Comment();
        long count = commentRepository.count() + 1;
        String nextId = String.format("CMT%03d", count);
        comment.setCommentId(nextId);
        comment.setCommentText(request.getCommentText());
        comment.setCommentType(request.getCommentType());
        comment.setCreatedBy(CurrentUser.userId());

        if (request.getTestOrderId() != null) {
            TestOrder order = testOrderRepository.findById(request.getTestOrderId())
                    .orElseThrow(() -> new RuntimeException("Test Order not found"));
            comment.setTestOrder(order);
        }

        if (request.getTestResultId() != null) {
            TestResult result = testResultRepository.findById(request.getTestResultId())
                    .orElseThrow(() -> new RuntimeException("Test Result not found"));
            comment.setTestResult(result);
        }

        Comment saved = commentRepository.save(comment);
        return toResponse(saved);
    }

    @Override
    public CommentResponse updateComment(String id, CommentRequest request) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        comment.setCommentText(request.getCommentText());
        comment.setCommentType(request.getCommentType());
        comment.setUpdatedBy(CurrentUser.userId());
        comment.setUpdatedAt(java.time.OffsetDateTime.now());

        Comment updated = commentRepository.save(comment);
        return toResponse(updated);
    }

    @Override
    public void deleteComment(String id) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));
        comment.setIsDeleted(true);
        commentRepository.save(comment);
    }

    @Override
    public List<CommentResponse> getCommentsByTestOrderId(String testOrderId) {
        return commentRepository.findByTestOrder_TestOrderId(testOrderId)
                .stream().map(this::toResponse).toList();
    }

    @Override
    public List<CommentResponse> getCommentsByTestResultId(String testResultId) {
        return commentRepository.findByTestResult_TestResultId(testResultId)
                .stream().map(this::toResponse).toList();
    }

    private CommentResponse toResponse(Comment comment) {
        String creatorName = getUserFullName(comment.getCreatedBy());
        return CommentResponse.builder()
                .commentId(comment.getCommentId())
                .commentText(comment.getCommentText())
                .commentType(comment.getCommentType())
                .isDeleted(comment.getIsDeleted())
                .createdAt(comment.getCreatedAt())
                .createdBy(comment.getCreatedBy())
                .createdByName(creatorName)
                .testOrderId(comment.getTestOrder() != null ? comment.getTestOrder().getTestOrderId() : null)
                .testResultId(comment.getTestResult() != null ? comment.getTestResult().getTestResultId() : null)
                .build();
    }
    // ==========================================================
    // ⭐ LẤY FULL NAME TỪ IAM SERVICE
    // ==========================================================
    private String getUserFullName(String userId) {
        try {
            String url = "http://localhost:8081/api/internal/users/" + userId;

            var response = restTemplate.getForObject(url, Map.class);

            if (response != null && response.get("fullName") != null) {
                return response.get("fullName").toString();
            }
        } catch (Exception e) {
            System.out.println("⚠ Cannot fetch user full name for id = " + userId);
        }
        return null;
    }
}
