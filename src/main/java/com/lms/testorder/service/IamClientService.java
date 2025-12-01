package com.lms.testorder.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class IamClientService {

    private final RestTemplate restTemplate;

    @Value("${iam.api.key}")
    private String apiKey;

    @Value("${iam.base.url}")
    private String iamBaseUrl;

    public String getUserByEmail(String email) {

        // prepare headers
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-API-KEY", apiKey);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        String url = iamBaseUrl + "/internal/users/by-email?email=" + email;

        ResponseEntity<String> response =
                restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

        return response.getBody();
    }
    public String getUserById(Long id) {

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-API-KEY", apiKey);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        String url = iamBaseUrl + "/internal/users/by-id/" + id;

        ResponseEntity<String> response =
                restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

        return response.getBody();
    }

}