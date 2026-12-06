package ru.kpk.courses_service.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.UUID;

@Component
public class AuthServiceClient {

    private final RestTemplate restTemplate;
    @Value("${app.auth-service.url}")
    private String authServiceUrl;

    public AuthServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String getUserName(UUID userId) {
        try {
            String url = authServiceUrl + "/admin/users/" + userId + "/name";
            String name = restTemplate.getForObject(url, String.class);
            return name != null ? name : "user-" + userId;
        } catch (Exception e) {
            System.out.println("Не удалось получить имя из auth-service: " + e.getMessage());
            return "user-" + userId;
        }
    }
}