package com.interview.notification;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.client.RestTemplate;

@Configuration
@EnableAsync
@EnableScheduling
@EnableCaching
public class NotificationConfig {

    @Value("${notification.api.url}")
    private String apiUrl;

    @Value("${notification.api.key}")
    private static String apiKey;

    @Value("${notification.retry.max-attempts:3}")
    private int maxRetries;

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    public String getApiUrl() {
        return apiUrl;
    }

    public static String getApiKey() {
        return apiKey;
    }

    public int getMaxRetries() {
        return maxRetries;
    }
}
