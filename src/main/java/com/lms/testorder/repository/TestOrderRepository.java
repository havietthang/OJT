package com.lms.testorder.repository;

import com.lms.testorder.entity.TestOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TestOrderRepository extends JpaRepository<TestOrder, String> {
    List<TestOrder> findByPatientMedicalRecordIdAndIsDeletedFalse(String patientMedicalRecordId);
}
