package org.example;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/user")
    public ResponseEntity<Map<String, String>> userFallback() {
        return ResponseEntity.status(503)
                .body(Map.of(
                        "status", "SERVICE_UNAVAILABLE",
                        "message", "User service is currently unavailable. Try again later.",
                        "code", "CB_USER_SERVICE"
                ));
    }

    @GetMapping("/notification")
    public ResponseEntity<Map<String, String>> notificationFallback() {
        return ResponseEntity.status(503)
                .body(Map.of(
                        "status", "SERVICE_UNAVAILABLE",
                        "message", "Notification service is currently unavailable. Try again later.",
                        "code", "CB_NOTIFICATION_SERVICE"
                ));
    }
}
