package com.healthrx.hiring;

import com.healthrx.hiring.dto.GenerateWebhookRequest;
import com.healthrx.hiring.dto.GenerateWebhookResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlowService {

    private final HiringClient hiringClient;
    private final SolverProperties props;
    private final SqlSolverService sqlSolverService;

    public void execute() throws Exception {
        // 1) Ask for webhook + token
        GenerateWebhookRequest req = new GenerateWebhookRequest(props.getName(), props.getRegNo(), props.getEmail());
        log.info("Requesting webhook/token for regNo={} name={} email={}", props.getRegNo(), props.getName(), props.getEmail());
        GenerateWebhookResponse resp = hiringClient.generateWebhook(req);

        log.info("Received webhook: {}", resp.webhook());
        log.info("Received accessToken (JWT): {}...", resp.accessToken().substring(0, Math.min(12, resp.accessToken().length())));

        // 2) Solve SQL based on regNo parity by reading queries/q1.sql or q2.sql
        String finalQuery = sqlSolverService.resolveFinalQuery(props.getRegNo());
        log.info("Resolved finalQuery: s{}", finalQuery);

        // 2.5) "Store" the result locally (simple persistence for audit)
        Path out = Path.of("target", "solution.txt");
        Files.createDirectories(out.getParent());
        String stamped = "# Saved at " + LocalDateTime.now() + System.lineSeparator() + finalQuery + System.lineSeparator();
        Files.writeString(out, stamped);
        log.info("Stored finalQuery at {}", out.toAbsolutePath());

        // 3) Submit to webhook with JWT in Authorization header
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(HttpHeaders.AUTHORIZATION, resp.accessToken());

        hiringClient.submitFinalQuery(resp.webhook(), headers, finalQuery);
        log.info("Submission sent to webhook successfully.");
    }
}
