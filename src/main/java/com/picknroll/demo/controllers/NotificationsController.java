package com.picknroll.demo.controllers;

import com.picknroll.demo.interceptors.JwtInterceptor;
import com.picknroll.demo.models.dtos.NotificationOptInRequest;
import com.picknroll.demo.models.dtos.NotificationOptInResponse;
import com.picknroll.demo.services.NotificationOptInServices;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/activity/notifications")
@CrossOrigin(origins = {
        "https://1290520169185280062.discordsays.com",
        "https://1308185877419130891.discordsays.com"
})
public class NotificationsController {

    static final String FORBIDDEN_BODY = "{\"error\":\"Forbidden\"}";

    private final NotificationOptInServices notificationOptInServices;

    public NotificationsController(NotificationOptInServices notificationOptInServices) {
        this.notificationOptInServices = notificationOptInServices;
    }

    @GetMapping
    public ResponseEntity<?> get(HttpServletRequest request) {
        String userId = currentUserId(request);
        if (userId == null) {
            return new ResponseEntity<>(FORBIDDEN_BODY, HttpStatus.FORBIDDEN);
        }
        return ResponseEntity.ok(notificationOptInServices.getStatus(userId));
    }

    @PutMapping
    public ResponseEntity<?> put(
            @RequestBody(required = false) NotificationOptInRequest body,
            HttpServletRequest request) {
        String userId = currentUserId(request);
        if (userId == null) {
            return new ResponseEntity<>(FORBIDDEN_BODY, HttpStatus.FORBIDDEN);
        }
        boolean enabled = body == null || body.getEnabled() == null || Boolean.TRUE.equals(body.getEnabled());
        NotificationOptInResponse status = notificationOptInServices.setEnabled(userId, enabled);
        return ResponseEntity.ok(status);
    }

    private String currentUserId(HttpServletRequest request) {
        Object attribute = request.getAttribute(JwtInterceptor.USER_DATA_ATTRIBUTE);
        if (!(attribute instanceof Claims claims)) {
            return null;
        }
        Object id = claims.get("id");
        return id == null ? null : id.toString();
    }
}
