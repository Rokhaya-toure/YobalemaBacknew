package com.yobalema.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class MessageDto {
    private MessageDto() {}

    public record SendRequest(
            @NotBlank @Size(max = 255) String contenue,
            @NotNull @JsonProperty("receiver_id") Long receiverId) {}

    public record SendResponse(boolean success, String message, Integer id) {}

    public record Conversation(
            Long userId, String userName, String userPhoto,
            String lastMessage, String lastMessageDate, int unreadCount) {}

    public record Item(
            Integer id, String contenue, String date,
            Long senderId, Long receiverId,
            String senderName, String senderPhoto,
            @JsonProperty("isMine") boolean isMine) {}

    public record OtherUser(Long id, String name, String photo) {}

    public record ConversationDetail(List<Item> messages, OtherUser otherUser) {}
}
