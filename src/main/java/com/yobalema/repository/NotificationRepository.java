package com.yobalema.repository;

import com.yobalema.entity.Notification;
import com.yobalema.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Integer> {

    List<Notification> findByUserOrderByIdDesc(User user);

    List<Notification> findByUserAndLueFalseOrderByIdDesc(User user);

    @Modifying(clearAutomatically = true)
    @Query("update Notification n set n.lue = true where n.user = :user and n.lue = false")
    int markAllRead(@Param("user") User user);
}
