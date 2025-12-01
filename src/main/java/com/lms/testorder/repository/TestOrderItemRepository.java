package com.lms.testorder.repository;

import com.lms.testorder.entity.TestOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TestOrderItemRepository extends JpaRepository<TestOrderItem, String> {
    List<TestOrderItem> findByTestOrder_TestOrderId(String testOrderId);
    void deleteByTestOrder_TestOrderId(String testOrderId);

    @Query("SELECT MAX(t.testOrderItemId) FROM TestOrderItem t")
    String findMaxId();  // 👈 Thêm dòng này

}
