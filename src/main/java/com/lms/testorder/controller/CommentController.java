package com.lms.testorder.controller;

import com.lms.testorder.dto.*;
import com.lms.testorder.service.CommentService;
import com.lms.testorder.config.AuthUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    // ============================
    // 🟢 CREATE COMMENT
    // privilege: ADD_COMMENT
    // ============================
    @PostMapping
    public ResponseEntity<?> create(@RequestBody CommentRequest request) {

        if (!AuthUtils.hasPrivilege("ADD_COMMENT")) {
            return ResponseEntity.status(403).body(null);
        }

        return ResponseEntity.ok(commentService.createComment(request));
    }

    // ============================
    // 🟡 UPDATE COMMENT
    // privilege: MODIFY_COMMENT
    // ============================
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable String id,
                                    @RequestBody CommentRequest request) {

        if (!AuthUtils.hasPrivilege("MODIFY_COMMENT")) {
            return ResponseEntity.status(403).body(null);
        }

        return ResponseEntity.ok(commentService.updateComment(id, request));
    }

    // ============================
    // 🔴 DELETE COMMENT
    // privilege: DELETE_COMMENT
    // ============================
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {

        if (!AuthUtils.hasPrivilege("DELETE_COMMENT")) {
            return ResponseEntity.status(403).body(null);
        }

        commentService.deleteComment(id);
        return ResponseEntity.noContent().build();
    }

    // ============================
    // 🔍 GET COMMENTS BY ORDER
    // privilege: REVIEW_TEST_ORDER
    // (hoặc quyền bạn muốn dùng để xem comment)
    // ============================
    @GetMapping("/order/{orderId}")
    public ResponseEntity<?> getByOrder(@PathVariable String orderId) {

        if (!AuthUtils.hasPrivilege("REVIEW_TEST_ORDER")) {
            return ResponseEntity.status(403).body(null);
        }

        return ResponseEntity.ok(commentService.getCommentsByTestOrderId(orderId));
    }

    // ============================
    // 🔍 GET COMMENTS BY RESULT
    // privilege: REVIEW_TEST_ORDER
    // ============================
    @GetMapping("/result/{resultId}")
    public ResponseEntity<?> getByResult(@PathVariable String resultId) {

        if (!AuthUtils.hasPrivilege("REVIEW_TEST_ORDER")) {
            return ResponseEntity.status(403).body(null);
        }

        return ResponseEntity.ok(commentService.getCommentsByTestResultId(resultId));
    }
}
