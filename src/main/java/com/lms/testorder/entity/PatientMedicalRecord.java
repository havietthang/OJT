package com.lms.testorder.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "patient_medical_records")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientMedicalRecord {

    @Id
    @Column(name = "patient_medical_record_id")
    private String patientMedicalRecordId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @Column(name = "record_type")
    private String recordType;

    @Column(name = "medical_history")
    private String medicalHistory;

    @Column(name = "current_medications")
    private String currentMedications;

    @Column(name = "allergies")
    private String allergies;

    @Column(name = "clinical_notes")
    private String clinicalNotes;

    @Column(name = "last_test_date")
    private LocalDate lastTestDate;

    @Column(name = "patient_age_at_record")
    private Integer patientAgeAtRecord;

    @Column(name = "record_date")
    private LocalDate recordDate = LocalDate.now();

    @Column(name = "version_number")
    private Integer versionNumber = 1;

    @Column(name = "is_current")
    private Boolean isCurrent = true;

    @Column(name = "is_deleted")
    private Boolean isDeleted = false;

    @Column(name = "created_at")
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "updated_by")
    private String updatedBy;
}
