package com.lms.testorder.dto;

import com.lms.testorder.entity.enums.GenderEnum;
import lombok.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientResponse {
    private String patientId;
    private String patientCode;
    private String fullName;
    private LocalDate dateOfBirth;   // ✅ Giữ LocalDate
    private GenderEnum gender;
    private String address;
    private String phoneNumber;
    private String email;
    private String identityNumber;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private Boolean isActive;
    private Boolean isDeleted;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
