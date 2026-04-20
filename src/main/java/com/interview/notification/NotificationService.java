package com.interview.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    @Autowired
    private NotificationClient notificationClient;

    private List<Notification> notificationLog = new ArrayList<>();

    @Async
    public void sendNotification(Notification notification) {
        log.info("Processing notification {}", notification);
        notification.setStatus("PROCESSING");

        boolean success;
        if ("EMAIL".equals(notification.getChannel())) {
            success = notificationClient.sendEmail(
                    notification.getRecipient(), notification.getSubject(), notification.getBody());
        } else {
            success = notificationClient.sendSms(
                    notification.getRecipient(), notification.getBody());
        }

        notification.setStatus(success ? "SENT" : "FAILED");
        notificationLog.add(notification);
        log.info("Notification {} completed with status {}", notification.getId(), notification.getStatus());
    }

    public void sendBulkNotifications(List<Notification> notifications) {
        for (Notification notification : notifications) {
            sendNotification(notification);
        }
    }

    @Cacheable("notifications")
    public Notification getNotification(String id) {
        return notificationLog.stream()
                .filter(n -> id.equals(n.getId()))
                .findFirst()
                .orElse(null);
    }

    @Cacheable("stats")
    public Map<String, Long> getStats() {
        return notificationLog.stream()
                .collect(Collectors.groupingBy(Notification::getStatus, Collectors.counting()));
    }

    @Scheduled(fixedRate = 30000)
    public void retryFailedNotifications() {
        log.info("Checking for failed notifications to retry...");
        for (Notification notification : notificationLog) {
            if ("FAILED".equals(notification.getStatus())) {
                log.info("Retrying notification {}", notification.getId());
                sendNotification(notification);
            }
        }
    }

    public List<Notification> getAllNotifications() {
        return notificationLog;
    }
}
