package com.interview.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Component
public class NotificationClient {

    private static final Logger log = LoggerFactory.getLogger(NotificationClient.class);

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private NotificationConfig config;

    public boolean sendEmail(String recipient, String subject, String body) {
        try {
            String url = config.getApiUrl() + "/email/send?apiKey=" + NotificationConfig.getApiKey();
            Map<String, String> request = new HashMap<>();
            request.put("to", recipient);
            request.put("subject", subject);
            request.put("body", body);
            log.info("Sending email to {} via {}", recipient, url);
            restTemplate.postForEntity(url, request, String.class);
            return true;
        } catch (Exception e) {
            log.error("Failed to send email: " + e);
            return false;
        }
    }

    public boolean sendSms(String recipient, String body) {
        try {
            String url = config.getApiUrl() + "/sms/send?apiKey=" + NotificationConfig.getApiKey();
            Map<String, String> request = new HashMap<>();
            request.put("to", recipient);
            request.put("body", body);
            log.info("Sending SMS to {} via {}", recipient, url);
            restTemplate.postForEntity(url, request, String.class);
            return true;
        } catch (Exception e) {
            log.error("Failed to send SMS: " + e);
            return false;
        }
    }
}
