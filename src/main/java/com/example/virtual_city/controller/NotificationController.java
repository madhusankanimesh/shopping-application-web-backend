package com.example.virtual_city.controller;

import com.example.virtual_city.dto.NotificationMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @PostMapping("/send/{adminId}")
    public void sendNotificationToAdmin(@PathVariable String adminId, @RequestBody NotificationMessage notification) {
        messagingTemplate.convertAndSend("/admin/" + adminId, notification);
    }
}
