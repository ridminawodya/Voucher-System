package com.vouchersystem.service;

import com.vouchersystem.model.Notification;
import com.vouchersystem.model.NotificationType;
import com.vouchersystem.repository.NotificationRepository;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public void send(String voucherId, String userId, NotificationType type) {
        Notification notification = new Notification();
        notification.setVoucherId(voucherId);
        notification.setUserId(userId);
        notification.setType(type);
        notificationRepository.save(notification);
    }
}
