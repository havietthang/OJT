package com.lms.testorder.service;

import com.lms.testorder.entity.TestOrderItem;

public interface TestOrderItemService {
    TestOrderItem updateStatus(String itemId, String newStatus);
}
