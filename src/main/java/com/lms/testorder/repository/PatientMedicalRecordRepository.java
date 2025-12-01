package com.lms.testorder.repository;

import com.lms.testorder.entity.PatientMedicalRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PatientMedicalRecordRepository extends JpaRepository<PatientMedicalRecord, String> {
    List<PatientMedicalRecord> findByPatient_PatientIdAndIsDeletedFalse(String patientId);
}
