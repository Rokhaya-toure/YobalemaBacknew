package com.yobalema.repository;

import com.yobalema.entity.Message;
import com.yobalema.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Integer> {

    @Query("select m from Message m where m.sendeur = :user or m.receive = :user order by m.date desc, m.id desc")
    List<Message> findAllOf(@Param("user") User user);

    @Query("select m from Message m where (m.sendeur = :a and m.receive = :b) or (m.sendeur = :b and m.receive = :a) order by m.date asc, m.id asc")
    List<Message> findBetween(@Param("a") User a, @Param("b") User b);
}
