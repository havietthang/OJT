package com.lms.testorder.service.impl;

import com.lms.testorder.entity.TestOrderItem;
import com.lms.testorder.repository.TestOrderItemRepository;
import com.lms.testorder.service.TestOrderItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TestOrderItemServiceImpl implements TestOrderItemService {

    private final TestOrderItemRepository repo;

    @Override
    public TestOrderItem updateStatus(String itemId, String newStatus) {

        TestOrderItem item = repo.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found"));

        item.setStatus(newStatus);

        return repo.save(item);
    }
}
