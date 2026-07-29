package com.mycotech.backend.service.dto;

import com.mycotech.backend.domain.enumeration.NotificationStatus;
import com.mycotech.backend.domain.enumeration.NotificationType;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycotech.backend.domain.AppNotification} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class AppNotificationDTO implements Serializable {

    private Long id;

    @NotNull
    private NotificationType notificationType;

    @NotNull
    private NotificationStatus status;

    @NotNull
    @Size(max = 160)
    private String title;

    @Lob
    private String message;

    @Size(max = 500)
    private String actionUrl;

    @NotNull
    private Instant createdAt;

    private Instant readAt;

    @NotNull
    private FarmDTO farm;

    private UserDTO recipient;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public NotificationType getNotificationType() {
        return notificationType;
    }

    public void setNotificationType(NotificationType notificationType) {
        this.notificationType = notificationType;
    }

    public NotificationStatus getStatus() {
        return status;
    }

    public void setStatus(NotificationStatus status) {
        this.status = status;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getActionUrl() {
        return actionUrl;
    }

    public void setActionUrl(String actionUrl) {
        this.actionUrl = actionUrl;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getReadAt() {
        return readAt;
    }

    public void setReadAt(Instant readAt) {
        this.readAt = readAt;
    }

    public FarmDTO getFarm() {
        return farm;
    }

    public void setFarm(FarmDTO farm) {
        this.farm = farm;
    }

    public UserDTO getRecipient() {
        return recipient;
    }

    public void setRecipient(UserDTO recipient) {
        this.recipient = recipient;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AppNotificationDTO)) {
            return false;
        }

        AppNotificationDTO appNotificationDTO = (AppNotificationDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, appNotificationDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "AppNotificationDTO{" +
            "id=" + getId() +
            ", notificationType='" + getNotificationType() + "'" +
            ", status='" + getStatus() + "'" +
            ", title='" + getTitle() + "'" +
            ", message='" + getMessage() + "'" +
            ", actionUrl='" + getActionUrl() + "'" +
            ", createdAt='" + getCreatedAt() + "'" +
            ", readAt='" + getReadAt() + "'" +
            ", farm=" + getFarm() +
            ", recipient=" + getRecipient() +
            "}";
    }
}
