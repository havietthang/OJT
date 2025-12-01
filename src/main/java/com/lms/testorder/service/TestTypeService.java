package com.lms.testorder.service;

import com.lms.testorder.entity.TestType;
import com.lms.testorder.repository.TestTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TestTypeService {

    private final TestTypeRepository repository;

    public List<TestType> getAll() {
        return repository.findAll();
    }
}
