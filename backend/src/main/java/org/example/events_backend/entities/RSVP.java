package org.example.events_backend.entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public class RSVP {
    @JsonProperty("user_id")
    private Integer userId;
    @JsonProperty("event_id")
    private Integer eventId;
    @JsonProperty("created_at")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm[:ss]")
    private LocalDateTime createtAt;


    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public LocalDateTime getCreatetAt() {
        return createtAt;
    }

    public void setCreatetAt(LocalDateTime eventTime) {
        this.createtAt = eventTime;
    }
}
