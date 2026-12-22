package com.yobalema.service;

import com.yobalema.entity.Notification;
import com.yobalema.entity.User;
import com.yobalema.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository repository;

    /** Équivalent de NotificationController::notify() en Symfony. */
    @Transactional
    public void notify(User user, String message, Integer reservationId, String type) {
        Notification n = new Notification();
        n.setUser(user);
        // la colonne "contenue" fait 255 caractères maximum
        n.setContenue(message.length() > 255 ? message.substring(0, 252) + "..." : message);
        n.setReservationId(reservationId);
        n.setType(type);
        repository.save(n);
    }
}
