package com.order.app.dto;

import java.time.LocalDateTime;

import com.order.app.model.Notification;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NotificationDTO {
    private Long id;
    private String message;
    private LocalDateTime createdAt;
    private Long referenceId;
    private String type;
    private Long userId;

    public NotificationDTO(Notification n) {
        this.id = n.getId();
        this.message = n.getMessage();
        this.createdAt = n.getCreatedAt();
        this.referenceId = n.getReferenceId();
        this.type = n.getType() != null ? n.getType().name() : null;
        this.userId = n.getUser() != null ? n.getUser().getId() : null;
    }
}
