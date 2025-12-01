package com.lms.testorder.controller;

import com.lms.testorder.dto.PatientRequest;
import com.lms.testorder.dto.PatientResponse;
import com.lms.testorder.dto.PatientMedicalRecordResponse;
import com.lms.testorder.service.PatientService;
import com.lms.testorder.service.PatientMedicalRecordService;
import com.lms.testorder.service.IamClientService;
import com.lms.testorder.config.AuthUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.lms.testorder.dto.PageResponse;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;
    private final PatientMedicalRecordService patientMedicalRecordService;
    private final IamClientService iamClientService;


    // ============================
    // 🟢 CREATE PATIENT
    // privilege: CREATE_TEST_ORDER
    // ============================
    @PostMapping
    public ResponseEntity<PatientResponse> create(@RequestBody PatientRequest request) {

        if (!AuthUtils.hasPrivilege("CREATE_TEST_ORDER")) {
            return ResponseEntity.status(403).body(null);
        }

        return ResponseEntity.ok(patientService.createPatient(request));
    }


    // ============================
    // 🟡 UPDATE PATIENT
    // privilege: MODIFY_TEST_ORDER
    // ============================
    @PutMapping("/{id}")
    public ResponseEntity<PatientResponse> update(@PathVariable String id,
                                                  @RequestBody PatientRequest request) {

        if (!AuthUtils.hasPrivilege("MODIFY_TEST_ORDER")) {
            return ResponseEntity.status(403).body(null);
        }

        return ResponseEntity.ok(patientService.updatePatient(id, request));
    }


    // ============================
    // 🔴 DELETE PATIENT
    // privilege: DELETE_TEST_ORDER
    // ============================
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {

        if (!AuthUtils.hasPrivilege("DELETE_TEST_ORDER")) {
            return ResponseEntity.status(403).build();
        }

        patientService.deletePatient(id);
        return ResponseEntity.noContent().build();
    }


    // ============================
    // 🔍 GET ALL PATIENTS
    // ============================
    @GetMapping
    public ResponseEntity<?> getAll(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String patientId,
            @RequestParam(required = false) String fullName,
            @RequestParam(required = false) String email) {

        if (!AuthUtils.hasPrivilege("CREATE_TEST_ORDER") &&
                !AuthUtils.hasPrivilege("MODIFY_TEST_ORDER") &&
                !AuthUtils.hasPrivilege("DELETE_TEST_ORDER")) {
            return ResponseEntity.status(403).body(null);
        }

        // Nếu có page và size thì trả về phân trang, ngược lại trả về tất cả
        if (page != null && size != null) {
            System.out.println("Controller - Received params: page=" + page + ", size=" + size
                    + ", patientId=" + patientId + ", fullName=" + fullName + ", email=" + email);
            return ResponseEntity.ok(patientService.getAllPatientsPaged(
                    page, size, patientId, fullName, email));
        }

        return ResponseEntity.ok(patientService.getAllPatients());
    }


    // ============================
    // 🔍 GET ONE PATIENT
    // ============================
    @GetMapping("/{id}")
    public ResponseEntity<PatientResponse> getById(@PathVariable String id) {

        if (!AuthUtils.hasPrivilege("CREATE_TEST_ORDER") &&
            !AuthUtils.hasPrivilege("MODIFY_TEST_ORDER") &&
            !AuthUtils.hasPrivilege("DELETE_TEST_ORDER")) {
            return ResponseEntity.status(403).body(null);
        }
        return ResponseEntity.ok(patientService.getPatientById(id));
    }


    // ============================
    // 🔍 GET MEDICAL RECORDS BY PATIENT ID
    // ============================
    @GetMapping("/{patientId}/medical-records")
    public ResponseEntity<?> getMedicalRecordsByPatientId(
            @PathVariable String patientId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String recordId,
            @RequestParam(required = false) String recordType,
            @RequestParam(required = false) String lastTestDate) {

        if (!AuthUtils.hasPrivilege("CREATE_TEST_ORDER") &&
            !AuthUtils.hasPrivilege("MODIFY_TEST_ORDER") &&
            !AuthUtils.hasPrivilege("DELETE_TEST_ORDER")) {
            return ResponseEntity.status(403).body(null);
        }

        // Nếu có page và size thì trả về phân trang, ngược lại trả về tất cả
        if (page != null && size != null) {
            return ResponseEntity.ok(patientMedicalRecordService.getRecordsByPatientPaged(
                    patientId, page, size, recordId, recordType, lastTestDate));
        }

        return ResponseEntity.ok(patientMedicalRecordService.getRecordsByPatient(patientId));
    }



}
