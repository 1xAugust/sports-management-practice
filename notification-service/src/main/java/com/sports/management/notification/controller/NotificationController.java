package com.sports.management.notification.controller;
import com.sports.management.notification.messaging.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationConsumer consumer;
    public NotificationController(NotificationConsumer consumer) { this.consumer = consumer; }
    @GetMapping public List<MatchFinishedEvent> getNotifications() { return consumer.getEvents(); }
}
