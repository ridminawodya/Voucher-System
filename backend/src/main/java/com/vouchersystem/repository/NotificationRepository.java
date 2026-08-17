package com.vouchersystem.repository;

import com.vouchersystem.model.Notification;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface NotificationRepository extends MongoRepository<Notification, String> {
    List<Notification> findByUserIdOrderBySentAtDesc(String userId);
}
