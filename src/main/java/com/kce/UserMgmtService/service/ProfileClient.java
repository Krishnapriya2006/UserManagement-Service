package com.kce.UserMgmtService.service;

import com.kce.UserMgmtService.dto.RegistrationProfileInitRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class ProfileClient {

    private final WebClient webClient;
    private final String profileBaseUrl;

    public ProfileClient(WebClient webClient,
                         @Value("${profile.service.url}") String profileBaseUrl) {
        this.webClient = webClient;
        this.profileBaseUrl = profileBaseUrl;
    }

    public void initProfile(String jwtToken, RegistrationProfileInitRequest req) {
        webClient.post()
                .uri(profileBaseUrl + "/api/profile/init")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtToken)
                .bodyValue(req)
                .retrieve()
                .toBodilessEntity()
                .block(); // sync call (easy for your project)
    }
}
