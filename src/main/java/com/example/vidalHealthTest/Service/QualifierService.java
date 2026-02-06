package com.example.vidalHealthTest.Service;

import com.example.vidalHealthTest.dto.WebhookRequest;
import com.example.vidalHealthTest.dto.WebhookResponse;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class QualifierService {

    private static final String GENERATE_WEBHOOK_URL =
            "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    
    private static final boolean TEST_MODE = false;

    private final RestTemplate restTemplate = new RestTemplate();

    public void executeFlow() {

        System.out.println("Application started...");

        WebhookRequest request = new WebhookRequest(
                "John Doe",
                "REG12347",   
                "john@example.com"
        );

        System.out.println("Sending generateWebhook request...");

        WebhookResponse response = restTemplate.postForObject(
                GENERATE_WEBHOOK_URL,
                request,
                WebhookResponse.class
        );

        if (response == null) {
            throw new RuntimeException("Webhook generation failed");
        }

        System.out.println("Webhook generated successfully");
        System.out.println("Webhook URL: " + response.getWebhook());
        System.out.println("JWT Token: " + response.getAccessToken());

        String finalSqlQuery = getFinalSqlQuery();

        System.out.println("\nFINAL SQL QUERY:");
        System.out.println(finalSqlQuery);

        if (TEST_MODE) {
            System.out.println("\nTEST MODE ENABLED – API submission skipped");
            return;
        }

        submitFinalQuery(
                response.getWebhook(),
                response.getAccessToken(),
                finalSqlQuery
        );

        System.out.println("SQL query submitted successfully!");
    }

    private String getFinalSqlQuery() {

        return """
        SELECT
            d.DEPARTMENT_NAME,
            emp_salary.total_salary AS SALARY,
            CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS EMPLOYEE_NAME,
            TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE
        FROM (
            SELECT
                e.EMP_ID,
                e.DEPARTMENT,
                SUM(p.AMOUNT) AS total_salary,
                RANK() OVER (
                    PARTITION BY e.DEPARTMENT
                    ORDER BY SUM(p.AMOUNT) DESC
                ) AS salary_rank
            FROM EMPLOYEE e
            JOIN PAYMENTS p
                ON e.EMP_ID = p.EMP_ID
            WHERE DAY(p.PAYMENT_TIME) <> 1
            GROUP BY e.EMP_ID, e.DEPARTMENT
        ) emp_salary
        JOIN EMPLOYEE e
            ON emp_salary.EMP_ID = e.EMP_ID
        JOIN DEPARTMENT d
            ON emp_salary.DEPARTMENT = d.DEPARTMENT_ID
        WHERE emp_salary.salary_rank = 1
        """;
    }

    private void submitFinalQuery(
            String webhookUrl,
            String accessToken,
            String finalQuery
    ) {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", accessToken); 

        Map<String, String> body = new HashMap<>();
        body.put("finalQuery", finalQuery);

        HttpEntity<Map<String, String>> entity =
                new HttpEntity<>(body, headers);

        restTemplate.exchange(
                webhookUrl,
                HttpMethod.POST,
                entity,
                String.class
        );
    }
}
