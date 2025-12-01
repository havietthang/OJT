package com.lms.testorder.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.Date;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import com.fasterxml.jackson.databind.JsonNode;
import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonBackReference;



@Entity
@Table(name = "test_orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestOrder {
    @Id
    @Column(name = "test_order_id")
    private String testOrderId;

    @Column(name = "patient_id")
    private String patientId;

    @Column(name = "patient_medical_record_id")
    private String patientMedicalRecordId;

    @Column(name = "order_number")
    private String orderNumber;

    private String patientName;
    private Integer age;
    private String gender;
    private String phoneNumber;
    private String email;
    private String address;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;


    private String status;
    private String priority;
    private String clinicalNotes;

    @Column(name = "medical_record_snapshot", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private JsonNode medicalRecordSnapshot;

    private Boolean isDeleted;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
    @OneToMany(mappedBy = "testOrder", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference
    private java.util.List<TestOrderItem> testOrderItems;

}
