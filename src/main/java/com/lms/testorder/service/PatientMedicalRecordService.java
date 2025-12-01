package com.lms.testorder.service;

import com.lms.testorder.dto.PatientMedicalRecordRequest;
import com.lms.testorder.dto.PatientMedicalRecordResponse;
import com.lms.testorder.dto.PageResponse;
import java.util.List;

public interface PatientMedicalRecordService {
    PatientMedicalRecordResponse createRecord(PatientMedicalRecordRequest request);
    PatientMedicalRecordResponse updateRecord(String id, PatientMedicalRecordRequest request);
    List<PatientMedicalRecordResponse> getRecordsByPatient(String patientId);
    PageResponse<PatientMedicalRecordResponse> getRecordsByPatientPaged(
            String patientId, int page, int size, String recordId, String recordType, String lastTestDate);
    PatientMedicalRecordResponse getRecordById(String id);
    void deleteRecord(String id);
}
