package com.lms.testorder.service;

import com.lms.testorder.dto.*;
import java.util.List;

public interface TestOrderService {
    List<TestOrderResponse> getAllOrders();
    List<TestOrderResponse> getOrdersByMedicalRecordId(String recordId);
    PageResponse<TestOrderResponse> getOrdersByMedicalRecordIdPaged(String recordId, int page, int size);
    TestOrderResponse getOrderById(String id);
    TestOrderResponse createOrder(TestOrderCreateRequest request);
    TestOrderResponse updateOrder(String id, TestOrderUpdateRequest request);
    void deleteOrder(String id);
}
