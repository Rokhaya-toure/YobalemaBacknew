package com.yobalema.controller;

import com.yobalema.dto.MessageDto;
import com.yobalema.entity.Message;
import com.yobalema.entity.User;
import com.yobalema.exception.BadRequestException;
import com.yobalema.exception.ResourceNotFoundException;
import com.yobalema.repository.MessageRepository;
import com.yobalema.service.CurrentUserService;
import com.yobalema.util.DateFmt;
import com.yobalema.util.Ids;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageRepository messageRepository;
    private final CurrentUserService currentUser;

    // 💌 Envoyer un message
    @PostMapping
    @Transactional
    public MessageDto.SendResponse send(@Valid @RequestBody MessageDto.SendRequest req) {
        User sender = currentUser.require();
        User receiver = currentUser.findById(req.receiverId())
                .orElseThrow(() -> new ResourceNotFoundException("Destinataire introuvable"));
        if (Ids.same(sender, receiver)) {
            throw new BadRequestException("Vous ne pouvez pas vous envoyer un message");
        }

        Message message = new Message();
        message.setContenue(req.contenue());
        message.setDate(LocalDate.now());
        message.setSendeur(sender);
        message.setReceive(receiver);
        messageRepository.save(message);

        return new MessageDto.SendResponse(true, "Message envoyé", message.getId());
    }

    // 📋 Liste des conversations (dernier message avec chaque utilisateur)
    @GetMapping("/conversations")
    @Transactional(readOnly = true)
    public List<MessageDto.Conversation> conversations() {
        User me = currentUser.require();
        Map<Long, MessageDto.Conversation> result = new LinkedHashMap<>();

        for (Message m : messageRepository.findAllOf(me)) { // du plus récent au plus ancien
            User other = Ids.same(m.getSendeur(), me) ? m.getReceive() : m.getSendeur();
            Long otherId = Ids.of(other);
            result.computeIfAbsent(otherId, id -> new MessageDto.Conversation(
                    id,
                    other.getNom() + " " + other.getPrenom(),
                    other.getPhoto(),
                    m.getContenue(),
                    DateFmt.dt(m.getDate()),
                    0));
        }
        return new ArrayList<>(result.values());
    }

    // 💬 Messages d'une conversation
    @GetMapping("/conversation/{otherUserId}")
    @Transactional(readOnly = true)
    public MessageDto.ConversationDetail conversation(@PathVariable Long otherUserId) {
        User me = currentUser.require();
        User other = currentUser.findById(otherUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));

        List<MessageDto.Item> items = messageRepository.findBetween(me, other).stream()
                .map(m -> new MessageDto.Item(
                        m.getId(),
                        m.getContenue(),
                        DateFmt.dt(m.getDate()),
                        Ids.of(m.getSendeur()),
                        Ids.of(m.getReceive()),
                        m.getSendeur().getNom() + " " + m.getSendeur().getPrenom(),
                        m.getSendeur().getPhoto(),
                        Ids.same(m.getSendeur(), me)))
                .toList();

        return new MessageDto.ConversationDetail(items,
                new MessageDto.OtherUser(Ids.of(other), other.getNom() + " " + other.getPrenom(), other.getPhoto()));
    }
}
