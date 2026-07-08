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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;

/** {@code /api/v1/notifications/**} — in-app inbox and preferences. */
@RestController
@RequestMapping("/api/v1/notifications")
class NotificationController {

    private final NotificationService notificationService;

    NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Operation(summary = "Get Inbox", description = "Retrieves notifications for a user.")
    @GetMapping
    List<NotificationDto> inbox(@RequestParam UUID recipientId,
                                @RequestParam(defaultValue = "false") boolean unreadOnly) {
        return notificationService.forRecipient(recipientId, unreadOnly);
    }

    @Operation(summary = "Get Filing Feed", description = "Retrieves notifications for a specific filing.")
    @GetMapping("/filing/{filingId}")
    List<NotificationDto> filingFeed(@PathVariable UUID filingId) {
        return notificationService.forFiling(filingId);
    }

    @Operation(summary = "Mark Read", description = "Marks a notification as read.")
    @PostMapping("/{notificationId}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void markRead(@PathVariable UUID notificationId) {
        notificationService.markRead(notificationId);
    }

    @Operation(summary = "Set Preference", description = "Updates notification preferences for a user.")
    @PostMapping("/preferences")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void setPreference(@RequestBody @jakarta.validation.Valid PreferenceRequest r) {
        notificationService.setPreference(r.userId(), r.category(), r.inApp(), r.email());
    }

    @Schema(description = "Request to update notification preferences")
    record PreferenceRequest(
            @Schema(description = "User ID") @NotNull UUID userId,
            @Schema(description = "Notification Category") @NotBlank String category,
            @Schema(description = "In-App Notification Preference") boolean inApp,
            @Schema(description = "Email Notification Preference") boolean email) {
    }
}
