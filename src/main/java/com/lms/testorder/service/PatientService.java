package com.lms.testorder.service;

import com.lms.testorder.dto.PatientRequest;
import com.lms.testorder.dto.PatientResponse;
import com.lms.testorder.dto.PageResponse;
import java.util.List;

public interface PatientService {
    PatientResponse createPatient(PatientRequest request);
    PatientResponse updatePatient(String id, PatientRequest request);
    void deletePatient(String id);
    List<PatientResponse> getAllPatients();
    PageResponse<PatientResponse> getAllPatientsPaged(int page, int size, String patientId, String fullName, String email);
    PatientResponse getPatientById(String id);
}
