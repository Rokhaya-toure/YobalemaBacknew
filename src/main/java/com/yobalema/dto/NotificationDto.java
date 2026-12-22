package com.yobalema.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.yobalema.entity.Notification;
import com.yobalema.util.DateFmt;

public final class NotificationDto {
    private NotificationDto() {}

    public record Item(
            Integer id,
            String message,
            boolean lu,
            @JsonProperty("created_at") String createdAt,
            @JsonProperty("reservation_id") Integer reservationId,
            String type) {

        public static Item from(Notification n) {
            return new Item(n.getId(), n.getContenue(), n.isLue(),
                    DateFmt.iso(n.getCreatedAt()), n.getReservationId(), n.getType());
        }
    }
}
