package com.sip.psm.service;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    private static final String BREVO_URL = "https://api.brevo.com/v3/smtp/email";

    private final RestTemplate restTemplate;

    @Value("${app.mail.enabled}")
    private boolean enabled;

    @Value("${BREVO_API_KEY:}")
    private String apiKey;

    @Value("${MAIL_FROM:}")
    private String from;

    public EmailService() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(10000);
        this.restTemplate = new RestTemplate(factory);
    }

    /** Envoie un email. Une erreur d'envoi ne doit jamais faire echouer l'inscription. */
    public void send(String to, String subject, String text) {
        if (!enabled) {
            log.info("Email desactive (MAIL_ENABLED=false). A: {} | Sujet: {} | {}", to, subject, text);
            return;
        }
        if (apiKey.isBlank() || from.isBlank()) {
            log.error("BREVO_API_KEY ou MAIL_FROM manquant : email non envoye vers {}", to);
            return;
        }
        try {
            Map<String, Object> body = Map.of(
                    "sender", Map.of("email", from.trim()),
                    "to", List.of(Map.of("email", to)),
                    "subject", subject,
                    "textContent", text);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(List.of(MediaType.APPLICATION_JSON));
            headers.set("api-key", apiKey.trim());

            restTemplate.postForEntity(BREVO_URL, new HttpEntity<>(body, headers), String.class);
            log.info("Email envoye vers {}", to);
        } catch (HttpStatusCodeException e) {
            log.error("Echec envoi email vers {} : {} {}", to, e.getStatusCode(), e.getResponseBodyAsString());
        } catch (Exception e) {
            log.error("Echec envoi email vers {} : {}", to, e.getMessage());
        }
    }
}