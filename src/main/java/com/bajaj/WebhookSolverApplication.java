package com.bajaj;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import java.util.Map;

@SpringBootApplication
public class WebhookSolverApplication {

    public static void main(String[] args) {
        SpringApplication.run(WebhookSolverApplication.class, args);
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    public CommandLineRunner run(RestTemplate restTemplate) {
        return args -> {
            String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

            HttpHeaders headers1 = new HttpHeaders();
            headers1.setContentType(MediaType.APPLICATION_JSON);

            String requestBody = "{\n" +
                    "    \"name\": \"Atharva Kharade\",\n" +
                    "    \"regNo\": \"ADT23SOCB1378\",\n" +
                    "    \"email\": \"atharvak6363@gmail.com\"\n" +
                    "}";

            HttpEntity<String> request1 = new HttpEntity<>(requestBody, headers1);

            ResponseEntity<Map> response1 = null;
            for (int i = 0; i < 4; i++) {
                try {
                    response1 = restTemplate.exchange(generateUrl, HttpMethod.POST, request1, Map.class);
                    System.out.println("generateWebhook succeeded on attempt " + (i + 1));
                    break;
                } catch (Exception e) {
                    System.out.println("Attempt " + (i + 1) + " failed: " + e.getMessage());
                    if (i < 3) Thread.sleep(2000);
                }
            }

            if (response1 == null || response1.getBody() == null) {
                System.out.println("All 4 attempts failed. Exiting.");
                return;
            }

            Map<?, ?> body1 = response1.getBody();
            String webhookUrl  = (String) body1.get("webhook");
            String accessToken = (String) body1.get("accessToken");

            System.out.println("Webhook URL  : " + webhookUrl);
            System.out.println("Access Token : " + accessToken);

            String finalQuery = "SELECT e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME, " +
                    "COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT " +
                    "FROM EMPLOYEE e1 " +
                    "JOIN DEPARTMENT d ON e1.DEPARTMENT = d.DEPARTMENT_ID " +
                    "LEFT JOIN EMPLOYEE e2 ON e1.DEPARTMENT = e2.DEPARTMENT AND e2.DOB > e1.DOB " +
                    "GROUP BY e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME " +
                    "ORDER BY e1.EMP_ID DESC";

            String submitBody = "{\"finalQuery\": \"" + finalQuery + "\"}";

            try {
                HttpHeaders headers2 = new HttpHeaders();
                headers2.setContentType(MediaType.APPLICATION_JSON);
                headers2.set("Authorization", accessToken);

                ResponseEntity<String> response2 = restTemplate.exchange(
                        webhookUrl, HttpMethod.POST,
                        new HttpEntity<>(submitBody, headers2), String.class
                );
                System.out.println("Success with raw token!");
                System.out.println("Submission Status : " + response2.getStatusCode());
                System.out.println("Submission Body   : " + response2.getBody());
                return;
            } catch (Exception e) {
                System.out.println("Raw token failed: " + e.getMessage());
            }
        };
    }
}