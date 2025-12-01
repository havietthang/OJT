package com.lms.testorder.service.impl;

import com.lms.testorder.config.CurrentUser;
import com.lms.testorder.dto.*;
import com.lms.testorder.entity.Patient;
import com.lms.testorder.entity.enums.GenderEnum;
import com.lms.testorder.repository.PatientRepository;
import com.lms.testorder.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;

    @Override
    public PatientResponse createPatient(PatientRequest request) {
        long count = patientRepository.count() + 1;
        String nextId = String.format("P%03d", count);

        Patient patient = new Patient();
        patient.setPatientId(nextId);
        patient.setPatientCode(nextId);
        patient.setFullName(request.getFullName());

        // ✅ Bảo vệ an toàn kiểu dữ liệu LocalDate
        if (request.getDateOfBirth() != null) {
            patient.setDateOfBirth(request.getDateOfBirth());
        } else {
            patient.setDateOfBirth(LocalDate.now()); // fallback tạm (hoặc có thể ném exception)
        }

        patient.setGender(request.getGender());
        patient.setAddress(request.getAddress());
        patient.setPhoneNumber(request.getPhoneNumber());
        patient.setEmail(request.getEmail());
        patient.setIdentityNumber(request.getIdentityNumber());
        patient.setEmergencyContactName(request.getEmergencyContactName());
        patient.setEmergencyContactPhone(request.getEmergencyContactPhone());
        patient.setCreatedBy(CurrentUser.userId());
        patient.setCreatedAt(OffsetDateTime.now());
        patient.setUpdatedAt(OffsetDateTime.now());
        patient.setIsActive(true);
        patient.setIsDeleted(false);

        patientRepository.save(patient);
        return toResponse(patient);
    }

    @Override
    public PatientResponse updatePatient(String id, PatientRequest request) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found"));

        patient.setFullName(request.getFullName());
        if (request.getDateOfBirth() != null) {
            patient.setDateOfBirth(request.getDateOfBirth());
        }
        patient.setGender(request.getGender());
        patient.setAddress(request.getAddress());
        patient.setPhoneNumber(request.getPhoneNumber());
        patient.setEmail(request.getEmail());
        patient.setUpdatedBy(CurrentUser.userId());
        patient.setUpdatedAt(OffsetDateTime.now());

        patientRepository.save(patient);
        return toResponse(patient);
    }

    @Override
    public void deletePatient(String id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found"));
        patient.setIsDeleted(true);
        patientRepository.save(patient);
    }

    @Override
    public List<PatientResponse> getAllPatients() {
        return patientRepository.findAll().stream()
                .filter(p -> !Boolean.TRUE.equals(p.getIsDeleted()))
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public PatientResponse getPatientById(String id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found"));
        return toResponse(patient);
    }

    // ✅ Convert sang DTO Response
    private PatientResponse toResponse(Patient patient) {
        return PatientResponse.builder()
                .patientId(patient.getPatientId())
                .patientCode(patient.getPatientCode())
                .fullName(patient.getFullName())
                .dateOfBirth(patient.getDateOfBirth())  // LocalDate → JSON ISO string
                .gender(patient.getGender())
                .address(patient.getAddress())
                .phoneNumber(patient.getPhoneNumber())
                .email(patient.getEmail())
                .identityNumber(patient.getIdentityNumber())
                .emergencyContactName(patient.getEmergencyContactName())
                .emergencyContactPhone(patient.getEmergencyContactPhone())
                .isActive(patient.getIsActive())
                .isDeleted(patient.getIsDeleted())
                .createdAt(patient.getCreatedAt())
                .updatedAt(patient.getUpdatedAt())
                .build();
    }
    @Override
    public PageResponse<PatientResponse> getAllPatientsPaged(int page, int size, String patientId, String fullName, String email) {
        // Lấy tất cả patients không bị xóa, rồi filter theo search params và phân trang thủ công
        // Note: Với database lớn, nên tạo query method trong repository để filter deleted và search

        System.out.println("Search params - patientId: " + patientId + ", fullName: " + fullName + ", email: " + email);

        List<Patient> allActivePatients = patientRepository.findAll().stream()
                .filter(p -> !Boolean.TRUE.equals(p.getIsDeleted()))
                .filter(p -> {
                    boolean matches = true;

                    // Filter by patientId
                    if (patientId != null && !patientId.trim().isEmpty()) {
                        String pId = (p.getPatientId() != null ? p.getPatientId() : "").toLowerCase();
                        String pCode = (p.getPatientCode() != null ? p.getPatientCode() : "").toLowerCase();
                        String searchId = patientId.trim().toLowerCase();
                        if (!pId.contains(searchId) && !pCode.contains(searchId)) {
                            matches = false;
                        }
                    }

                    // Filter by fullName
                    if (matches && fullName != null && !fullName.trim().isEmpty()) {
                        String pName = (p.getFullName() != null ? p.getFullName() : "").toLowerCase();
                        if (!pName.contains(fullName.trim().toLowerCase())) {
                            matches = false;
                        }
                    }

                    // Filter by email
                    if (matches && email != null && !email.trim().isEmpty()) {
                        String pEmail = (p.getEmail() != null ? p.getEmail() : "").toLowerCase();
                        if (!pEmail.contains(email.trim().toLowerCase())) {
                            matches = false;
                        }
                    }

                    return matches;
                })
                .collect(Collectors.toList());

        System.out.println("Filtered patients count: " + allActivePatients.size());

        int totalElements = allActivePatients.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        int start = page * size;

        List<PatientResponse> content = allActivePatients.stream()
                .skip(start)
                .limit(size)
                .map(this::toResponse)
                .collect(Collectors.toList());

        return PageResponse.<PatientResponse>builder()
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
