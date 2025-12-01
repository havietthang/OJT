package com.lms.testorder.controller;

import com.lms.testorder.dto.TestTypeResponse;
import com.lms.testorder.service.TestTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/test-types")
@RequiredArgsConstructor
public class TestTypeController {

    private final TestTypeService service;

    @GetMapping
    public List<TestTypeResponse> getAll() {
        return service.getAll()
                .stream()
                .map(TestTypeResponse::fromEntity)
                .toList();
    }

}
