package com.lms.testorder.controller;

import com.lms.testorder.dto.*;
import com.lms.testorder.service.PatientMedicalRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/medical-records")
@RequiredArgsConstructor
public class PatientMedicalRecordController {

    private final PatientMedicalRecordService recordService;

    // ✅ CREATE
    @PostMapping
    public PatientMedicalRecordResponse createRecord(@RequestBody PatientMedicalRecordRequest request) {
        return recordService.createRecord(request);
    }

    // ✅ UPDATE
    @PutMapping("/{id}")
    public PatientMedicalRecordResponse updateRecord(@PathVariable String id,
                                                     @RequestBody PatientMedicalRecordRequest request) {
        return recordService.updateRecord(id, request);
    }

    // ✅ GET by patient ID (quan trọng nhất)
    @GetMapping("/patient/{patientId}")
    public List<PatientMedicalRecordResponse> getRecordsByPatient(@PathVariable String patientId) {
        return recordService.getRecordsByPatient(patientId);
    }

    // ✅ GET by record ID (xem chi tiết)
    @GetMapping("/{id}")
    public PatientMedicalRecordResponse getRecordById(@PathVariable String id) {
        return recordService.getRecordById(id);
    }

    // ✅ DELETE
    @DeleteMapping("/{id}")
    public void deleteRecord(@PathVariable String id) {
        recordService.deleteRecord(id);
    }
}
