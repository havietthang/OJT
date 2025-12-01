package com.lms.testorder.dto;

import lombok.Data;
import java.util.List;

@Data
public class ValidateTokenResponse {
    private boolean valid;
    private Long userId;
    private String email;
    private String fullName;
    private List<String> roles;
    private List<String> privileges;
}
