package com.platform.notification.internal;

import com.platform.notification.api.NotificationDto;
import com.platform.notification.api.NotificationService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/** {@code /api/v1/notifications/**} — in-app inbox and preferences. */
@RestController
@RequestMapping("/api/v1/notifications")
class NotificationController {

    private final NotificationService notificationService;

    NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    List<NotificationDto> inbox(@RequestParam UUID recipientId,
                                @RequestParam(defaultValue = "false") boolean unreadOnly) {
        return notificationService.forRecipient(recipientId, unreadOnly);
    }

    @GetMapping("/filing/{filingId}")
    List<NotificationDto> filingFeed(@PathVariable UUID filingId) {
        return notificationService.forFiling(filingId);
    }

    @PostMapping("/{notificationId}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void markRead(@PathVariable UUID notificationId) {
        notificationService.markRead(notificationId);
    }

    @PostMapping("/preferences")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void setPreference(@RequestBody @jakarta.validation.Valid PreferenceRequest r) {
        notificationService.setPreference(r.userId(), r.category(), r.inApp(), r.email());
    }

    record PreferenceRequest(
            @NotNull UUID userId,
            @NotBlank String category,
            boolean inApp,
            boolean email) {
    }
}
