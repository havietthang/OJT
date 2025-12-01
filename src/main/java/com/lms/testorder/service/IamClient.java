package com.lms.testorder.service;

import com.lms.testorder.dto.ValidateTokenResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class IamClient {

    private final RestTemplate restTemplate;

    public ValidateTokenResponse validateToken(String token, String apiKey) {

        String url = "http://localhost:8081/api/auth/external/validate-token";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);
        headers.set("x-api-key", apiKey);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        return restTemplate.postForObject(
                url,
                entity,
                ValidateTokenResponse.class
        );
    }
}
