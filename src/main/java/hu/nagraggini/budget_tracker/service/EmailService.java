package hu.nagraggini.budget_tracker.service;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Service
// Ez az osztály felel azért, hogy kiküldjük a validációs emailt a
// felhasználónak a JWT tokennel.
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private static final String BREVO_API_URL = "https://api.brevo.com/v3/smtp/email";

    private final RestClient restClient;

    @Value("${app.base-url}")
    private String baseUrl;

    @Value("${brevo.api-key}")
    private String apiKey;

    @Value("${brevo.sender-email}")
    private String from;

    @Value("${brevo.sender-name}")
    private String senderName;

    public EmailService() {
        this.restClient = RestClient.builder().build();
    }

    public void sendVerificationEmail(String email, String verificationToken) {
        log.info("Sending verification email to {}", email);

        String subject = "Email Verification";
        String path = "/req/signup/verify";
        String message = "Click the button below to verify your email address:";

        sendEmail(email, verificationToken, subject, path, message);
    }

    public void sendForgotPasswordEmail(String email, String resetToken) {
        String subject = "Password Reset Request";
        String path = "/req/reset-password";
        String message = "Click the button below to reset your password:";

        sendEmail(email, resetToken, subject, path, message);
    }

    private void sendEmail(String email, String token, String subject, String path, String message) {

        String actionUrl = UriComponentsBuilder.fromUriString(baseUrl)
                .path(path)
                .queryParam("token", token)
                .toUriString();

        String content = """
                <div style="font-family: Arial, sans-serif; max-width: 600px; margin: auto; padding: 20px; border-radius: 8px; background-color: #f9f9f9; text-align: center;">
                    <h2 style="color: #333;">%s</h2>
                    <p style="font-size: 16px; color: #555;">%s</p>
                    <a href="%s" style="display: inline-block; margin: 20px 0; padding: 10px 20px; font-size: 16px; color: #fff; background-color: #fb40c6; text-decoration: none; border-radius: 5px;">Proceed</a>
                    <p style="font-size: 14px; color: #777;">Or copy and paste this link into your browser:</p>
                    <p style="font-size: 14px; color: #007bff;">%s</p>
                    <p style="font-size: 12px; color: #aaa;">This is an automated message. Please do not reply.</p>
                </div>
                """
                .formatted(subject, message, actionUrl, actionUrl);

        // A Brevo API által elvárt JSON kérés összeállítása.
        Map<String, Object> requestBody = Map.of(
                "sender", Map.of(
                        "name", senderName,
                        "email", from),
                "to", List.of(
                        Map.of("email", email)),
                "subject", subject,
                "htmlContent", content);

        try {
            // Email küldése a Brevo HTTPS API-n keresztül.
            restClient.post()
                    .uri(BREVO_API_URL)
                    .header("api-key", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .toBodilessEntity();

            log.info("Email successfully sent to {}", email);

        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", email, e.getMessage(), e);

            throw new IllegalStateException(
                    "Sending the email failed.", e);
        }
    }
}