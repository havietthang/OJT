package com.lms.testorder.repository;

import com.lms.testorder.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, String> {
    List<Comment> findByTestOrder_TestOrderId(String testOrderId);
    List<Comment> findByTestResult_TestResultId(String testResultId);
}
