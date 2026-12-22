package com.yobalema.controller;

import com.yobalema.dto.ApiMessage;
import com.yobalema.dto.NotificationDto;
import com.yobalema.entity.Notification;
import com.yobalema.entity.User;
import com.yobalema.exception.ForbiddenException;
import com.yobalema.exception.ResourceNotFoundException;
import com.yobalema.repository.NotificationRepository;
import com.yobalema.service.CurrentUserService;
import com.yobalema.util.Ids;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationRepository notificationRepository;
    private final CurrentUserService currentUser;

    // 📋 Toutes mes notifications
    @GetMapping
    @Transactional(readOnly = true)
    public List<NotificationDto.Item> all() {
        User me = currentUser.require();
        return notificationRepository.findByUserOrderByIdDesc(me).stream().map(NotificationDto.Item::from).toList();
    }

    // 🔔 Non lues
    @GetMapping("/non-lues")
    @Transactional(readOnly = true)
    public List<NotificationDto.Item> unread() {
        User me = currentUser.require();
        return notificationRepository.findByUserAndLueFalseOrderByIdDesc(me).stream().map(NotificationDto.Item::from).toList();
    }

    // ✅✅ Tout marquer comme lu
    @PatchMapping("/tout-lire")
    @Transactional
    public ApiMessage readAll() {
        notificationRepository.markAllRead(currentUser.require());
        return new ApiMessage("Toutes les notifications ont été marquées comme lues");
    }

    // ✅ Marquer une notification comme lue
    @PatchMapping("/{id}/lire")
    @Transactional
    public ApiMessage read(@PathVariable Integer id) {
        Notification n = findOwned(id);
        n.setLue(true);
        return new ApiMessage("Notification marquée comme lue");
    }

    // 🗑️ Supprimer
    @DeleteMapping("/{id}")
    @Transactional
    public ApiMessage delete(@PathVariable Integer id) {
        notificationRepository.delete(findOwned(id));
        return new ApiMessage("Notification supprimée");
    }

    private Notification findOwned(Integer id) {
        Notification n = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification introuvable"));
        if (!Ids.same(n.getUser(), currentUser.require())) {
            throw new ForbiddenException("Accès interdit");
        }
        return n;
    }
}
