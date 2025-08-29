package com.healthrx.hiring;

import lombok.SneakyThrows;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class SqlSolverService {

    @SneakyThrows
    public String resolveFinalQuery(String regNo) {
        // Pick query file based on last two digits parity
        int lastTwo = extractLastTwoDigits(regNo);
        boolean isOdd = lastTwo % 2 != 0;
        String file = isOdd ? "queries/q1.sql" : "queries/q2.sql";
        ClassPathResource res = new ClassPathResource(file);
        byte[] bytes = res.getContentAsByteArray();
        return new String(bytes, StandardCharsets.UTF_8).trim();
    }

    private int extractLastTwoDigits(String regNo) {
        // Get trailing digits and take last two; default 0 if not present
        String digits = regNo.replaceAll("\D", "");
        if (digits.length() >= 2) {
            return Integer.parseInt(digits.substring(digits.length() - 2));
        } else if (digits.length() == 1) {
            return Integer.parseInt(digits);
        } else {
            return 0;
        }
    }
}
