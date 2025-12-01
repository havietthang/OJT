package com.lms.testorder.service.impl;

import com.lms.testorder.config.CurrentUser;
import com.lms.testorder.dto.PatientMedicalRecordRequest;
import com.lms.testorder.dto.PatientMedicalRecordResponse;
import com.lms.testorder.entity.Patient;
import com.lms.testorder.entity.PatientMedicalRecord;
import com.lms.testorder.repository.PatientMedicalRecordRepository;
import com.lms.testorder.repository.PatientRepository;
import com.lms.testorder.service.PatientMedicalRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.lms.testorder.dto.PageResponse;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Transactional
public class PatientMedicalRecordServiceImpl implements PatientMedicalRecordService {

    private final PatientMedicalRecordRepository repository;
    private final PatientRepository patientRepository; // ✅ THÊM DÒNG NÀY

    @Override
    public PatientMedicalRecordResponse createRecord(PatientMedicalRecordRequest request) {
        long count = repository.count() + 1;
        String nextId = String.format("PMR%03d", count);

        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        PatientMedicalRecord record = PatientMedicalRecord.builder()
                .patientMedicalRecordId(nextId)
                .patient(patient)
                .recordType(request.getRecordType())
                .medicalHistory(request.getMedicalHistory())
                .currentMedications(request.getCurrentMedications())
                .allergies(request.getAllergies())
                .clinicalNotes(request.getClinicalNotes())
                .lastTestDate(request.getLastTestDate())
                .patientAgeAtRecord(request.getPatientAgeAtRecord())

                // ✅ Gán mặc định cho 3 field quan trọng
                .recordDate(LocalDate.now())
                .versionNumber(1)          // <--- THÊM DÒNG NÀY
                .isCurrent(true)           // <--- THÊM DÒNG NÀY (đánh dấu bản hiện tại)

                .createdBy(CurrentUser.userId())
                .createdAt(OffsetDateTime.now())
                .updatedAt(OffsetDateTime.now())
                .isDeleted(false)
                .build();

        repository.save(record);
        return toResponse(record);
    }
    @Override
    public PatientMedicalRecordResponse updateRecord(String id, PatientMedicalRecordRequest request) {
        PatientMedicalRecord record = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medical Record not found"));

        // Nếu có field mới thì update
        if (request.getRecordType() != null) record.setRecordType(request.getRecordType());
        if (request.getMedicalHistory() != null) record.setMedicalHistory(request.getMedicalHistory());
        if (request.getCurrentMedications() != null) record.setCurrentMedications(request.getCurrentMedications());
        if (request.getAllergies() != null) record.setAllergies(request.getAllergies());
        if (request.getClinicalNotes() != null) record.setClinicalNotes(request.getClinicalNotes());
        if (request.getLastTestDate() != null) record.setLastTestDate(request.getLastTestDate());
        if (request.getPatientAgeAtRecord() != null) record.setPatientAgeAtRecord(request.getPatientAgeAtRecord());

        record.setUpdatedAt(OffsetDateTime.now());
        record.setUpdatedBy(CurrentUser.userId());

        repository.save(record);
        return toResponse(record);
    }


    @Override
    public List<PatientMedicalRecordResponse> getRecordsByPatient(String patientId) {
        return repository.findByPatient_PatientIdAndIsDeletedFalse(patientId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public PatientMedicalRecordResponse getRecordById(String id) {
        PatientMedicalRecord record = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Record not found"));
        return toResponse(record);
    }

    @Override
    public void deleteRecord(String id) {
        PatientMedicalRecord record = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Record not found"));
        record.setIsDeleted(true);
        repository.save(record);
    }

    private PatientMedicalRecordResponse toResponse(PatientMedicalRecord record) {
        return PatientMedicalRecordResponse.builder()
                .patientMedicalRecordId(record.getPatientMedicalRecordId())
                .patientId(record.getPatient().getPatientId())
                .recordType(record.getRecordType())
                .medicalHistory(record.getMedicalHistory())
                .currentMedications(record.getCurrentMedications())
                .allergies(record.getAllergies())
                .clinicalNotes(record.getClinicalNotes())
                .lastTestDate(record.getLastTestDate())
                .patientAgeAtRecord(record.getPatientAgeAtRecord())

                .recordDate(record.getRecordDate())
                .versionNumber(record.getVersionNumber())
                .isCurrent(record.getIsCurrent())
                .isDeleted(record.getIsDeleted())
                .createdAt(record.getCreatedAt())
                .updatedAt(record.getUpdatedAt())
                .createdBy(record.getCreatedBy())
                .updatedBy(record.getUpdatedBy())
                .build();
    }
    @Override
    public PageResponse<PatientMedicalRecordResponse> getRecordsByPatientPaged(
            String patientId, int page, int size, String recordId, String recordType, String lastTestDate) {
        // Lấy tất cả records của patient không bị xóa, rồi filter theo search params và phân trang thủ công
        List<PatientMedicalRecord> allRecords = repository.findByPatient_PatientIdAndIsDeletedFalse(patientId)
                .stream()
                .filter(r -> {
                    boolean matches = true;

                    // Filter by recordId
                    if (recordId != null && !recordId.trim().isEmpty()) {
                        String rId = (r.getPatientMedicalRecordId() != null ? r.getPatientMedicalRecordId() : "").toLowerCase();
                        if (!rId.contains(recordId.trim().toLowerCase())) {
                            matches = false;
                        }
                    }

                    // Filter by recordType
                    if (matches && recordType != null && !recordType.trim().isEmpty()) {
                        String rType = (r.getRecordType() != null ? r.getRecordType() : "").toLowerCase();
                        if (!rType.contains(recordType.trim().toLowerCase())) {
                            matches = false;
                        }
                    }

                    // Filter by lastTestDate
                    if (matches && lastTestDate != null && !lastTestDate.trim().isEmpty()) {
                        if (r.getLastTestDate() != null) {
                            String recordDateStr = r.getLastTestDate().toString();
                            if (!recordDateStr.contains(lastTestDate.trim())) {
                                matches = false;
                            }
                        } else {
                            matches = false;
                        }
                    }

                    return matches;
                })
                .collect(Collectors.toList());

        int totalElements = allRecords.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        int start = page * size;

        List<PatientMedicalRecordResponse> content = allRecords.stream()
                .skip(start)
                .limit(size)
                .map(this::toResponse)
                .collect(Collectors.toList());

        return PageResponse.<PatientMedicalRecordResponse>builder()
                .content(content)
                .page(page)
                .size(size)
                .totalElements(totalElements)
                .totalPages(totalPages)
                .first(page == 0)
                .last(page >= totalPages - 1)
                .build();
    }
}
