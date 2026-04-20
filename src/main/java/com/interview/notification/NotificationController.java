package com.interview.notification;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @PostMapping("/send")
    public ResponseEntity<String> send(@RequestBody Notification notification) {
        notification.setId(UUID.randomUUID().toString());
        notification.setStatus("PENDING");
        notification.setCreatedAt(LocalDateTime.now());
        notificationService.sendNotification(notification);
        return ResponseEntity.ok("Notification queued");
    }

    @PostMapping("/send-bulk")
    public ResponseEntity<String> sendBulk(@RequestBody List<Notification> notifications) {
        for (Notification notification : notifications) {
            notification.setId(UUID.randomUUID().toString());
            notification.setStatus("PENDING");
            notification.setCreatedAt(LocalDateTime.now());
        }
        notificationService.sendBulkNotifications(notifications);
        return ResponseEntity.ok("Bulk notifications queued");
    }

    @GetMapping("/{id}")
    public Notification getNotification(@PathVariable String id) {
        return notificationService.getNotification(id);
    }

    @GetMapping
    public List<Notification> getAllNotifications() {
        return notificationService.getAllNotifications();
    }

    @GetMapping("/stats")
    public Map<String, Long> getStats() {
        return notificationService.getStats();
    }
}
