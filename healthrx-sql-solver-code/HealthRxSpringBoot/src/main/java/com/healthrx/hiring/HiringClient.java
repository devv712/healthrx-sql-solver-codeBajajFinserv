package com.healthrx.hiring;

import com.healthrx.hiring.dto.GenerateWebhookRequest;
import com.healthrx.hiring.dto.GenerateWebhookResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class HiringClient {

    private final RestTemplate restTemplate;

    @Bean
    RestTemplate restTemplate(RestTemplateBuilder b) {
        return b
                .setConnectTimeout(Duration.ofSeconds(20))
                .setReadTimeout(Duration.ofSeconds(60))
                .build();
    }

    public GenerateWebhookResponse generateWebhook(GenerateWebhookRequest body) {
        String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
        ResponseEntity<GenerateWebhookResponse> res = restTemplate.postForEntity(url, body, GenerateWebhookResponse.class);
        if (!res.getStatusCode().is2xxSuccessful() || res.getBody() == null) {
            throw new IllegalStateException("Failed to generate webhook: " + res.getStatusCode());
        }
        return res.getBody();
    }

    public void submitFinalQuery(String webhookUrl, HttpHeaders headers, String finalQuery) {
        // Prefer the provided webhook; fallback to documented endpoint if webhook is blank
        String url = (webhookUrl != null && !webhookUrl.isBlank())
                ? webhookUrl
                : "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";

        Map<String, String> payload = Map.of("finalQuery", finalQuery);
        HttpEntity<Map<String, String>> entity = new HttpEntity<>(payload, headers);
        ResponseEntity<String> res = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

        if (!res.getStatusCode().is2xxSuccessful()) {
            throw new IllegalStateException("Submission failed: " + res.getStatusCode() + " body=" + res.getBody());
        }
    }
}
