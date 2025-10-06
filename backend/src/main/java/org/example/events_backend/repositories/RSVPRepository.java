package org.example.events_backend.repositories;

import org.example.events_backend.entities.RSVP;

public interface RSVPRepository {
    void saveRSVP(RSVP rsvp);
    boolean findRSVP(int eventId, int userId);
}
