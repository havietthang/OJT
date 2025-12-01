package com.lms.testorder.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class UserContext {
    private Long userId;
    private String email;
    private String fullName;
    private List<String> privileges;
}
