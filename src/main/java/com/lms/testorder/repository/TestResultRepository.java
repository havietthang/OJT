package com.lms.testorder.repository;

import com.lms.testorder.entity.TestResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestResultRepository extends JpaRepository<TestResult, String> {
    List<TestResult> findByTestOrderItem_TestOrderItemId(String testOrderItemId);
    List<TestResult> findByTestOrder_TestOrderId(String testOrderId);
}
