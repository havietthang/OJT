package com.lms.testorder.dto;

import com.lms.testorder.entity.PatientMedicalRecord;
import lombok.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientMedicalRecordResponse {
    private String patientMedicalRecordId;
    private String patientId;
    private String recordType;
    private String medicalHistory;
    private String currentMedications;
    private String allergies;
    private String clinicalNotes;
    private LocalDate lastTestDate;
    private Integer patientAgeAtRecord;
    private LocalDate recordDate;
    private Integer versionNumber;
    private Boolean isCurrent;
    private Boolean isDeleted;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private String createdBy;
    private String updatedBy;


    public static PatientMedicalRecordResponse fromEntity(PatientMedicalRecord entity) {
        return PatientMedicalRecordResponse.builder()
                .patientMedicalRecordId(entity.getPatientMedicalRecordId())
                .patientId(entity.getPatient().getPatientId())
                .recordType(entity.getRecordType())
                .medicalHistory(entity.getMedicalHistory())
                .currentMedications(entity.getCurrentMedications())
                .allergies(entity.getAllergies())
                .clinicalNotes(entity.getClinicalNotes())
                .lastTestDate(entity.getLastTestDate())
                .patientAgeAtRecord(entity.getPatientAgeAtRecord())

                .recordDate(entity.getRecordDate())
                .versionNumber(entity.getVersionNumber())
                .isCurrent(entity.getIsCurrent())
                .isDeleted(entity.getIsDeleted())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
