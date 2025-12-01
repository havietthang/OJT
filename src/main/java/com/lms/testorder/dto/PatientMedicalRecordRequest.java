package com.lms.testorder.dto;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientMedicalRecordRequest {
    private String patientId;
    private String recordType;
    private String medicalHistory;
    private String currentMedications;
    private String allergies;
    private String clinicalNotes;
    private LocalDate lastTestDate;
    private Integer patientAgeAtRecord;
    private String createdBy;
}
