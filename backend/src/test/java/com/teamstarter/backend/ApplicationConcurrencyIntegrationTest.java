
package com.teamstarter.backend;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@ExtendWith(OutputCaptureExtension.class)
class ApplicationConcurrencyIntegrationTest {

    @Container
    static final PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:16");

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${local.server.port}")
    private int port;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Test
    void onlyOneStaffMemberShouldApproveApplicationConcurrently(
            CapturedOutput output) throws Exception {

        // Create a test institution.
        Long institutionId = jdbcTemplate.queryForObject(
                "INSERT INTO institutions (name) VALUES (?) RETURNING id",
                Long.class,
                "Concurrency Test Institution"
        );

        // Create two synthetic staff accounts.
        String password = "test-password";

        jdbcTemplate.update(
                """
                INSERT INTO staff
                (name, email, role, institution_id, password_hash)
                VALUES (?, ?, ?, ?, ?)
                """,
                "Test Staff One",
                "staff.one@example.test",
                "STAFF",
                institutionId,
                passwordEncoder.encode(password)
        );

        jdbcTemplate.update(
                """
                INSERT INTO staff
                (name, email, role, institution_id, password_hash)
                VALUES (?, ?, ?, ?, ?)
                """,
                "Test Staff Two",
                "staff.two@example.test",
                "STAFF",
                institutionId,
                passwordEncoder.encode(password)
        );

        // Create an application with synthetic applicant details.
        String applicantName = "Synthetic Applicant Redwood";
        String applicantEmail = "redwood.applicant@example.test";
        String applicantPhone = "+15550001111";

        Long applicationId = jdbcTemplate.queryForObject(
                """
                INSERT INTO applications
                (applicant_name, applicant_email, applicant_phone,
                 status, institution_id)
                VALUES (?, ?, ?, 'PENDING', ?)
                RETURNING id
                """,
                Long.class,
                applicantName,
                applicantEmail,
                applicantPhone,
                institutionId
        );

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            // First staff member sends an approval request.
            Future<Integer> firstRequest =
                    executor.submit(() -> {
                        ready.countDown();
                        start.await();

                        return approveAs(
                                "staff.one@example.test",
                                password,
                                applicationId
                        );
                    });

            // Second staff member sends an approval request.
            Future<Integer> secondRequest =
                    executor.submit(() -> {
                        ready.countDown();
                        start.await();

                        return approveAs(
                                "staff.two@example.test",
                                password,
                                applicationId
                        );
                    });

            // Wait until both threads are ready.
            assertTrue(ready.await(10, TimeUnit.SECONDS));

            // Release both requests together.
            start.countDown();

            Integer firstResult =
                    firstRequest.get(30, TimeUnit.SECONDS);

            Integer secondResult =
                    secondRequest.get(30, TimeUnit.SECONDS);

            // Exactly one request must succeed with HTTP 204.
            long successCount = Stream.of(
                    firstResult,
                    secondResult
            ).filter(status -> status == 204).count();

            // The other request must receive HTTP 409 Conflict.
            long conflictCount = Stream.of(
                    firstResult,
                    secondResult
            ).filter(status -> status == 409).count();

            assertEquals(1, successCount);
            assertEquals(1, conflictCount);

            // Verify the final database state.
            String finalStatus = jdbcTemplate.queryForObject(
                    "SELECT status FROM applications WHERE id = ?",
                    String.class,
                    applicationId
            );

            assertEquals("APPROVED", finalStatus);

        } finally {
            start.countDown();
            executor.shutdownNow();
        }

        // Applicant personal information must not appear in logs.
        String logs = output.getAll();

        assertFalse(logs.contains(applicantName));
        assertFalse(logs.contains(applicantEmail));
        assertFalse(logs.contains(applicantPhone));
    }

    // Sends an authenticated approval request and returns its HTTP status.
    private int approveAs(
            String email,
            String password,
            Long applicationId) throws Exception {

        String credentials = Base64.getEncoder().encodeToString(
                (email + ":" + password)
                        .getBytes(StandardCharsets.UTF_8)
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                        "http://localhost:" + port +
                        "/api/applications/" + applicationId + "/approve"
                ))
                .header("Authorization", "Basic " + credentials)
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

        HttpResponse<Void> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.discarding()
        );

        return response.statusCode();
    }
}
