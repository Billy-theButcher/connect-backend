package com.ansh.instagram_backend.service;

import com.ansh.instagram_backend.model.Notification;
import com.ansh.instagram_backend.model.User;
import com.ansh.instagram_backend.repository.NotificationRepository;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public void createNotification(User recipient, User actor, String type, Long postId) {

        if (recipient.getId().equals(actor.getId())) {
            return;
        }

        Notification notification = new Notification();
        notification.setRecipient(recipient);
        notification.setActor(actor);
        notification.setType(type);
        notification.setPostId(postId);

        notificationRepository.save(notification);
    }
}