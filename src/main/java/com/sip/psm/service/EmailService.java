package com.sip.psm.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10)).build();

    @Value("${app.mail.enabled}")
    private boolean enabled;

    @Value("${BREVO_API_KEY:}")
    private String apiKey;

    @Value("${MAIL_FROM:}")
    private String from;

    /** Envoie un email via l'API Brevo. Une erreur d'envoi ne fait jamais echouer l'inscription. */
    public void send(String to, String subject, String text) {
        if (!enabled) {
            log.info("Email desactive (MAIL_ENABLED=false). A: {} | Sujet: {} | {}", to, subject, text);
            return;
        }
        if (apiKey.isBlank() || from.isBlank()) {
            log.error("Email non envoye : BREVO_API_KEY ou MAIL_FROM manquant");
            return;
        }
        try {
            String body = "{\"sender\":{\"email\":" + json(from) + "},"
                    + "\"to\":[{\"email\":" + json(to) + "}],"
                    + "\"subject\":" + json(subject) + ","
                    + "\"textContent\":" + json(text) + "}";
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.brevo.com/v3/smtp/email"))
                    .timeout(Duration.ofSeconds(15))
                    .header("api-key", apiKey)
                    .header("Content-Type", "application/json")
                    .header("accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() >= 200 && res.statusCode() < 300) {
                log.info("Email envoye a {}", to);
            } else {
                log.error("Echec envoi email vers {} : HTTP {} {}", to, res.statusCode(), res.body());
            }
        } catch (Exception e) {
            log.error("Echec envoi email vers {} : {}", to, e.getMessage());
        }
    }

    private static String json(String s) {
        if (s == null) return "\"\"";
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
            }
        }
        return sb.append("\"").toString();
    }
}
