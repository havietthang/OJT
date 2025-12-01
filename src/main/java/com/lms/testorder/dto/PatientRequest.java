package com.lms.testorder.dto;

import com.lms.testorder.entity.enums.GenderEnum;
import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientRequest {
    private String patientCode;
    private String fullName;
    private LocalDate dateOfBirth;
    private GenderEnum gender;
    private String address;
    private String phoneNumber;
    private String email;
    private String identityNumber;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private String createdBy;
}
